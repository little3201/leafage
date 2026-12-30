/*
 * Copyright(c) 2019-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package top.leafage.auth.identity.service.impl;

import org.springframework.cglib.beans.BeanCopier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;
import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import top.leafage.auth.identity.domain.GroupPrivilegeAction;
import top.leafage.auth.identity.domain.Privilege;
import top.leafage.auth.identity.domain.PrivilegeAction;
import top.leafage.auth.identity.domain.RolePrivilegeAction;
import top.leafage.auth.identity.domain.dto.PrivilegeDTO;
import top.leafage.auth.identity.domain.vo.PrivilegeVO;
import top.leafage.auth.identity.repository.*;
import top.leafage.auth.identity.service.PrivilegeService;
import top.leafage.common.data.core.domain.TreeNode;
import top.leafage.common.logging.annotation.OperationLog;

import java.util.*;
import java.util.stream.Collectors;

import static org.springframework.data.relational.core.query.Query.query;
import static top.leafage.common.core.constants.GlobalConstant.*;
import static top.leafage.common.data.core.converter.AbstractTreeNodeConverter.buildTree;

/**
 * privilege service impl.
 *
 * @author wq li
 */
@OperationLog("privileges")
@Service
public class PrivilegeServiceImpl implements PrivilegeService {

    private static final BeanCopier copier = BeanCopier.create(PrivilegeDTO.class, Privilege.class, false);

    private final RolePrivilegeRepository rolePrivilegeRepository;
    private final PrivilegeRepository privilegeRepository;
    private final GroupRepository groupRepository;
    private final UserRepository userRepository;
    private final GroupPrivilegeRepository groupPrivilegeRepository;
    private final AuthoritySyncService authoritySyncService;
    private final JdbcAggregateTemplate jdbcAggregateTemplate;

    /**
     * Constructor for PrivilegeServiceImpl.
     *
     * @param rolePrivilegeRepository a {@link RolePrivilegeRepository} object
     * @param privilegeRepository     a {@link PrivilegeRepository} object
     */
    public PrivilegeServiceImpl(RolePrivilegeRepository rolePrivilegeRepository,
                                PrivilegeRepository privilegeRepository, GroupRepository groupRepository,
                                UserRepository userRepository, GroupPrivilegeRepository groupPrivilegeRepository,
                                AuthoritySyncService authoritySyncService,
                                JdbcAggregateTemplate jdbcAggregateTemplate) {
        this.rolePrivilegeRepository = rolePrivilegeRepository;
        this.privilegeRepository = privilegeRepository;
        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
        this.groupPrivilegeRepository = groupPrivilegeRepository;
        this.authoritySyncService = authoritySyncService;
        this.jdbcAggregateTemplate = jdbcAggregateTemplate;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<PrivilegeVO> retrieve(int page, int size, String sortBy, boolean descending, String filters) {
        Pageable pageable = pageable(page, size, sortBy, descending);
        Criteria criteria = buildCriteria(filters, Privilege.class);
        criteria = criteria.and("superior_id").isNull();

        List<Privilege> privileges = jdbcAggregateTemplate.findAll(
                query(criteria).with(pageable),
                Privilege.class
        );
        // 查询总数
        long total = jdbcAggregateTemplate.count(query(criteria), Privilege.class);
        if (CollectionUtils.isEmpty(privileges)) {
            return new PageImpl<>(Collections.emptyList(), pageable, total);
        }

        Set<Long> ids = privileges.stream()
                .map(Privilege::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<Long, Long> countMap = privilegeRepository.countBySuperiorIdsGrouped(ids).stream()
                .collect(Collectors.toMap(
                        row -> (Long) row[0],  // superiorId
                        row -> (Long) row[1]   // count
                ));

        List<PrivilegeVO> voList = privileges.stream()
                .filter(entity -> Objects.nonNull(entity.getId()))
                .map(entity -> PrivilegeVO.from(
                        entity,
                        countMap.getOrDefault(entity.getId(), 0L)
                ))
                .toList();
        return new PageImpl<>(voList, pageable, total);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<TreeNode<Long>> tree(String username) {
        Assert.hasText(username, String.format(_MUST_NOT_BE_EMPTY, "username"));

        Map<Long, Set<String>> privilegeActionsMap = new HashMap<>();
        // Group
        groupRepository.findAllByMemberUsername(username)
                .stream().filter(group -> Objects.nonNull(group.getId()))
                .forEach(group -> {
                    groupPrivilegeRepository.findAllByGroupId(group.getId())
                            .forEach(gp -> mergeActions(gp.getPrivilegeId().getId(), groupActionValues(gp.getActions()),
                                    privilegeActionsMap));
                    if (group.getRoles() != null) {
                        group.getRoles().forEach(groupRole ->
                                rolePrivilegeRepository.findAllByRoleId(groupRole.getRoleId().getId())
                                        .forEach(rp -> mergeActions(rp.getPrivilegeId().getId(), roleActionValues(rp.getActions()),
                                                privilegeActionsMap)));
                    }
                });

        // Role
        userRepository.findByUsername(username).ifPresent(user -> {
            if (user.getRoles() != null) {
                user.getRoles().forEach(userRole ->
                        rolePrivilegeRepository.findAllByRoleId(userRole.getRoleId().getId())
                                .forEach(rp -> mergeActions(rp.getPrivilegeId().getId(), roleActionValues(rp.getActions()),
                                        privilegeActionsMap)));
            }
        });

        if (privilegeActionsMap.isEmpty()) {
            return Collections.emptyList();
        }
        List<Privilege> directPrivileges = privilegeRepository.findAllById(privilegeActionsMap.keySet());
        Map<Long, Privilege> privilegeMap = directPrivileges.stream()
                .filter(Privilege::isEnabled)
                .collect(Collectors.toMap(Privilege::getId, entity -> entity, (a, _) -> a));

        // 设置 actions
        privilegeActionsMap.forEach((id, actions) -> {
            Privilege privilege = privilegeMap.get(id);
            if (privilege != null) {
                privilege.setActions(actions.stream().map(PrivilegeAction::new).collect(Collectors.toSet()));
            }
        });

        expandPrivileges(privilegeMap);

        return toTreeNode(privilegeMap.values());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<PrivilegeVO> subset(Long superiorId) {
        Assert.notNull(superiorId, String.format(_MUST_NOT_BE_NULL, "superiorId"));

        List<Privilege> privileges = privilegeRepository.findAllBySuperiorId(superiorId);
        if (CollectionUtils.isEmpty(privileges)) {
            return Collections.emptyList();
        }

        Set<Long> ids = privileges.stream()
                .map(Privilege::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<Long, Long> countMap = privilegeRepository.countBySuperiorIdsGrouped(ids).stream()
                .collect(Collectors.toMap(
                        row -> (Long) row[0],  // superiorId
                        row -> (Long) row[1]   // count
                ));

        return privileges.stream()
                .filter(entity -> Objects.nonNull(entity.getId()))
                .map(entity -> PrivilegeVO.from(
                        entity,
                        countMap.getOrDefault(entity.getId(), 0L)
                ))
                .toList();
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public boolean enable(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);
        if (!privilegeRepository.existsById(id)) {
            throw new NoSuchElementException("privilege not found: " + id);
        }
        return privilegeRepository.updateEnabledById(id, Boolean.TRUE) > 0;
    }

    @Transactional
    @Override
    public boolean disable(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);
        if (!privilegeRepository.existsById(id)) {
            throw new NoSuchElementException("privilege not found: " + id);
        }
        return privilegeRepository.updateEnabledById(id, Boolean.FALSE) > 0;
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public PrivilegeVO modify(Long id, PrivilegeDTO dto) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);

        Privilege existing = privilegeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("privilege not found: " + id));
        if (!existing.getName().equals(dto.getName()) &&
                privilegeRepository.existsByName(dto.getName())) {
            throw new IllegalArgumentException("name already exists: " + dto.getName());
        }
        copier.copy(dto, existing, null);
        if (dto.getActions() != null) {
            existing.setActions(dto.getActions().stream()
                    .map(PrivilegeAction::new)
                    .collect(Collectors.toSet()));
        }
        Privilege entity = privilegeRepository.save(existing);

        String previousName = existing.getName();
        if (!previousName.equals(entity.getName())) {
            authoritySyncService.refreshAll();
        }
        return PrivilegeVO.from(entity);
    }

    private Set<String> groupActionValues(Set<GroupPrivilegeAction> actions) {
        return actions.stream().map(GroupPrivilegeAction::getAction).collect(Collectors.toSet());
    }

    private Set<String> roleActionValues(Set<RolePrivilegeAction> actions) {
        return actions.stream().map(RolePrivilegeAction::getAction).collect(Collectors.toSet());
    }

    private void mergeActions(Long privilegeId, Set<String> actions, Map<Long, Set<String>> map) {
        map.computeIfAbsent(privilegeId, _ -> new HashSet<>()).addAll(actions);
    }

    private Set<Long> collectMissingSuperiorIds(Map<Long, Privilege> privilegeMap) {
        return privilegeMap.values().stream()
                .map(Privilege::getSuperiorId)
                .filter(Objects::nonNull)
                .map(AggregateReference::getId)
                .filter(id -> !privilegeMap.containsKey(id))
                .collect(Collectors.toSet());
    }

    private void expandPrivileges(Map<Long, Privilege> privilegeMap) {
        Set<Long> toLoad;
        do {
            toLoad = collectMissingSuperiorIds(privilegeMap);
            if (toLoad.isEmpty()) {
                break;
            }

            privilegeRepository.findAllById(toLoad).stream()
                    .filter(Privilege::isEnabled)
                    .forEach(sup -> privilegeMap.putIfAbsent(sup.getId(), sup));

        } while (true);
    }

    private List<TreeNode<Long>> toTreeNode(Collection<Privilege> privileges) {
        List<TreeNode<Long>> nodes = privileges.stream().map(privilege -> {
            Map<String, Object> meta = new HashMap<>();
            meta.put("path", privilege.getPath());
            meta.put("redirect", privilege.getRedirect());
            meta.put("component", privilege.getComponent());
            if (privilege.getActions() != null) {
                meta.put("actions", privilege.getActions().stream()
                        .map(PrivilegeAction::getAction)
                        .collect(Collectors.toSet()));
            }
            return TreeNode.withId(privilege.getId())
                    .name(privilege.getName())
                    .superiorId(privilege.getSuperiorId() == null ? null : privilege.getSuperiorId().getId())
                    .meta(meta)
                    .build();
        }).toList();
        return buildTree(nodes);
    }

}
