/*
 *
 *  * Copyright(c) 2019-present the original author or authors.
 *  *
 *  * Licensed under the Apache License, Version 2.0 (the "License");
 *  * you may not use this file except in compliance with the License.
 *  * You may obtain a copy of the License at
 *  *
 *  *       https://www.apache.org/licenses/LICENSE-2.0
 *  *
 *  * Unless required by applicable law or agreed to in writing, software
 *  * distributed under the License is distributed on an "AS IS" BASIS,
 *  * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  * See the License for the specific language governing permissions and
 *  * limitations under the License.
 *
 */

package top.leafage.auth.identity.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;
import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import top.leafage.auth.identity.domain.GroupPrivilegeActions;
import top.leafage.auth.identity.domain.Privilege;
import top.leafage.auth.identity.domain.PrivilegeActions;
import top.leafage.auth.identity.domain.RolePrivilegeActions;
import top.leafage.auth.identity.domain.dto.PrivilegeDTO;
import top.leafage.auth.identity.domain.vo.PrivilegeVO;
import top.leafage.auth.identity.repository.GroupPrivilegesRepository;
import top.leafage.auth.identity.repository.GroupRepository;
import top.leafage.auth.identity.repository.PrivilegeRepository;
import top.leafage.auth.identity.repository.RolePrivilegesRepository;
import top.leafage.auth.identity.repository.RoleRepository;
import top.leafage.auth.identity.service.PrivilegeService;
import top.leafage.common.data.core.domain.TreeNode;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static org.springframework.data.relational.core.query.Query.query;
import static top.leafage.common.core.constants.GlobalConstant.ID_MUST_NOT_BE_NULL;
import static top.leafage.common.core.constants.GlobalConstant._MUST_NOT_BE_EMPTY;
import static top.leafage.common.core.constants.GlobalConstant._MUST_NOT_BE_NULL;
import static top.leafage.common.data.core.converter.AbstractTreeNodeConverter.buildTree;

/**
 * privilege service impl.
 *
 * @author wq li
 */
@Service
public class PrivilegeServiceImpl implements PrivilegeService {

    private final RolePrivilegesRepository rolePrivilegesRepository;
    private final PrivilegeRepository privilegeRepository;
    private final GroupRepository groupRepository;
    private final RoleRepository roleRepository;
    private final GroupPrivilegesRepository groupPrivilegesRepository;
    private final JdbcAggregateTemplate jdbcAggregateTemplate;

    /**
     * Constructor for PrivilegeServiceImpl.
     *
     * @param rolePrivilegesRepository a {@link RolePrivilegesRepository} object
     * @param privilegeRepository      a {@link PrivilegeRepository} object
     */
    public PrivilegeServiceImpl(RolePrivilegesRepository rolePrivilegesRepository,
                                PrivilegeRepository privilegeRepository, GroupRepository groupRepository,
                                RoleRepository roleRepository, GroupPrivilegesRepository groupPrivilegesRepository,
                                JdbcAggregateTemplate jdbcAggregateTemplate) {
        this.rolePrivilegesRepository = rolePrivilegesRepository;
        this.privilegeRepository = privilegeRepository;
        this.groupRepository = groupRepository;
        this.roleRepository = roleRepository;
        this.groupPrivilegesRepository = groupPrivilegesRepository;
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

        List<PrivilegeVO> voList = jdbcAggregateTemplate.findAll(query(criteria).with(pageable), Privilege.class)
                .stream().map(entity -> {
                    long count = privilegeRepository.countBySuperiorId(entity.getId());
                    return PrivilegeVO.from(entity, count);
                })
                .toList();
        return new PageImpl<>(voList, pageable, jdbcAggregateTemplate.count(query(criteria), Privilege.class));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<TreeNode<Long>> tree(String username) {
        Assert.hasText(username, String.format(_MUST_NOT_BE_EMPTY, "username"));

        Map<Long, Set<String>> privilegeActionsMap = new HashMap<>();
        // Group
        groupRepository.findAllByMemberUsername(username).forEach(group -> {
            groupPrivilegesRepository.findAllByGroupId(group.getId())
                    .forEach(gp -> mergeActions(gp.getPrivilegeId().getId(), groupActionValues(gp.getActions()),
                            privilegeActionsMap));
            if (group.getRoles() != null) {
                group.getRoles().forEach(groupRole ->
                        rolePrivilegesRepository.findAllByRoleId(groupRole.getRoleId().getId())
                                .forEach(rp -> mergeActions(rp.getPrivilegeId().getId(), roleActionValues(rp.getActions()),
                                        privilegeActionsMap)));
            }
        });

        // Role
        roleRepository.findAllByMemberUsername(username).forEach(role ->
                rolePrivilegesRepository.findAllByRoleId(role.getId())
                        .forEach(rp -> mergeActions(rp.getPrivilegeId().getId(), roleActionValues(rp.getActions()),
                                privilegeActionsMap))
        );

        if (privilegeActionsMap.isEmpty()) {
            return Collections.emptyList();
        }
        List<Privilege> directPrivileges = privilegeRepository.findAllById(privilegeActionsMap.keySet());
        Map<Long, Privilege> privilegeMap = directPrivileges.stream()
                .filter(Privilege::isEnabled)
                .collect(Collectors.toMap(Privilege::getId, entity -> entity, (a, b) -> a));

        // 设置 actions
        privilegeActionsMap.forEach((id, actions) -> {
            Privilege privilege = privilegeMap.get(id);
            if (privilege != null) {
                privilege.setActions(actions.stream().map(PrivilegeActions::new).collect(Collectors.toSet()));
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

        return privilegeRepository.findAllBySuperiorId(superiorId)
                .stream()
                .map(entity -> {
                    long count = privilegeRepository.countBySuperiorId(entity.getId());
                    return PrivilegeVO.from(entity, count);
                })
                .toList();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public PrivilegeVO fetch(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);

        return privilegeRepository.findById(id)
                .map(PrivilegeVO::from)
                .orElseThrow(() -> new NoSuchElementException("privilege log not found: " + id));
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
        return privilegeRepository.updateEnabledById(id) > 0;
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
        dto.applyTo(existing);
        Privilege entity = privilegeRepository.save(existing);
        return PrivilegeVO.from(entity);
    }

    private Set<String> groupActionValues(Set<GroupPrivilegeActions> actions) {
        return actions == null ? Set.of()
                : actions.stream().map(GroupPrivilegeActions::getAction).collect(Collectors.toSet());
    }

    private Set<String> roleActionValues(Set<RolePrivilegeActions> actions) {
        return actions == null ? Set.of()
                : actions.stream().map(RolePrivilegeActions::getAction).collect(Collectors.toSet());
    }

    private void mergeActions(Long privilegeId, Set<String> actions, Map<Long, Set<String>> map) {
        map.computeIfAbsent(privilegeId, key -> new HashSet<>()).addAll(actions);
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
            putIfNotNull(meta, "path", privilege.getPath());
            putIfNotNull(meta, "redirect", privilege.getRedirect());
            putIfNotNull(meta, "component", privilege.getComponent());
            putIfNotNull(meta, "icon", privilege.getIcon());
            if (privilege.getActions() != null) {
                meta.put("actions", privilege.getActions().stream()
                        .map(PrivilegeActions::getAction)
                        .collect(Collectors.toSet()));
            }
            return TreeNode.<Long>withId(privilege.getId())
                    .name(privilege.getName())
                    .superiorId(privilege.getSuperiorId() == null ? null : privilege.getSuperiorId().getId())
                    .meta(meta)
                    .build();
        }).toList();
        return buildTree(nodes);
    }

    private void putIfNotNull(Map<String, Object> meta, String key, Object value) {
        if (value != null) {
            meta.put(key, value);
        }
    }

}
