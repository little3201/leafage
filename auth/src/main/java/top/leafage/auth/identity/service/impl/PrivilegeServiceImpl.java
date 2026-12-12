/*
 *
 *  * Copyright(c) 2019-present the original author or authors.
 *  *
 *  * Licensed under the Apache License, Version 2.0 (the "License");
 *  * you may not use this file except in compliance with the License.
 *  * You may obtain a copy of the License at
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

import org.springframework.cglib.beans.BeanCopier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import top.leafage.auth.identity.domain.Privilege;
import top.leafage.auth.identity.domain.PrivilegeActions;
import top.leafage.auth.identity.domain.dto.PrivilegeDTO;
import top.leafage.auth.identity.domain.vo.PrivilegeVO;
import top.leafage.auth.identity.repository.*;
import top.leafage.auth.identity.service.PrivilegeService;
import top.leafage.common.data.core.domain.TreeNode;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.springframework.data.relational.core.query.Query.query;
import static top.leafage.common.core.constants.GlobalConstant.*;
import static top.leafage.common.data.core.converter.ModelToTreeNodeConverter.toTree;

/**
 * privilege service impl.
 *
 * @author wq li
 */
@Service
public class PrivilegeServiceImpl implements PrivilegeService {

    private static final BeanCopier copier = BeanCopier.create(PrivilegeDTO.class, Privilege.class, false);
    public final RoleMembersRepository roleMembersRepository;
    public final RolePrivilegesRepository rolePrivilegesRepository;
    private final PrivilegeRepository privilegeRepository;
    private final GroupMembersRepository groupMembersRepository;
    private final GroupRolesRepository groupRolesRepository;
    private final GroupPrivilegesRepository groupPrivilegesRepository;
    private final JdbcAggregateTemplate jdbcAggregateTemplate;

    /**
     * Constructor for PrivilegeServiceImpl.
     *
     * @param rolePrivilegesRepository a {@link RolePrivilegesRepository} object
     * @param privilegeRepository      a {@link PrivilegeRepository} object
     */
    public PrivilegeServiceImpl(RoleMembersRepository roleMembersRepository, RolePrivilegesRepository rolePrivilegesRepository,
                                PrivilegeRepository privilegeRepository, GroupMembersRepository groupMembersRepository, GroupRolesRepository groupRolesRepository, GroupPrivilegesRepository groupPrivilegesRepository, JdbcAggregateTemplate jdbcAggregateTemplate) {
        this.roleMembersRepository = roleMembersRepository;
        this.rolePrivilegesRepository = rolePrivilegesRepository;
        this.privilegeRepository = privilegeRepository;
        this.groupMembersRepository = groupMembersRepository;
        this.groupRolesRepository = groupRolesRepository;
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
        criteria = criteria.and("superiorId").isNull();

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
        groupMembersRepository.findAllByUsername(username).forEach(gm ->
                groupRolesRepository.findAllByGroupId(gm.getGroupId()).forEach(gr -> {
                    // GroupPrivileges
                    groupPrivilegesRepository.findAllByGroupId(gr.getGroupId())
                            .forEach(gp -> mergeActions(gp.getPrivilegeId().getId(), gp.getActions(), privilegeActionsMap));
                    // RolePrivileges (from GroupRole)
                    rolePrivilegesRepository.findAllByRoleId(gr.getRoleId().getId())
                            .forEach(rp -> mergeActions(rp.getPrivilegeId().getId(), rp.getActions(), privilegeActionsMap));
                })
        );

        // Role
        roleMembersRepository.findAllByUsername(username).forEach(rm ->
                rolePrivilegesRepository.findAllByRoleId(rm.getRoleId().getId())
                        .forEach(rp -> mergeActions(rp.getPrivilegeId().getId(), rp.getActions(), privilegeActionsMap))
        );

        if (privilegeActionsMap.isEmpty()) {
            return Collections.emptyList();
        }
        List<Privilege> directPrivileges = privilegeRepository.findAllById(privilegeActionsMap.keySet());
        Map<Long, Privilege> privilegeMap = directPrivileges.stream()
                .filter(Privilege::isEnabled)
                .collect(Collectors.toMap(Privilege::getId, Function.identity(), (a, b) -> a));

        // 设置 actions
        privilegeActionsMap.forEach((id, actions) -> {
            Privilege p = privilegeMap.get(id);
            if (p != null) {
                p.setActions(actions.stream().map(PrivilegeActions::new).collect(Collectors.toSet()));
            }
        });

        expandPrivileges(privilegeMap);

        List<Privilege> allPrivileges = new ArrayList<>(privilegeMap.values());
        Set<String> meta = Set.of("path", "redirect", "component", "icon", "actions");
        return toTree(allPrivileges, meta);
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
        copier.copy(dto, existing, null);
        Privilege entity = privilegeRepository.save(existing);
        return PrivilegeVO.from(entity);
    }

    private void mergeActions(Long privilegeId, Set<String> actions, Map<Long, Set<String>> map) {
        map.computeIfAbsent(privilegeId, k -> new HashSet<>()).addAll(actions);
    }

    private Set<Long> collectMissingSuperiorIds(Map<Long, Privilege> privilegeMap) {
        return privilegeMap.values().stream()
                .map(Privilege::getSuperiorId)
                .filter(Objects::nonNull)
                .filter(id -> !privilegeMap.containsKey(id.getId()))
                .collect(Collectors.toSet());
    }

    private void expandPrivileges(Map<Long, Privilege> privilegeMap) {
        Set<Long> toLoad;
        do {
            toLoad = collectMissingSuperiorIds(privilegeMap);
            if (toLoad.isEmpty()) break;

            privilegeRepository.findAllById(toLoad).stream()
                    .filter(Privilege::isEnabled)
                    .forEach(sup -> privilegeMap.putIfAbsent(sup.getId(), sup));

        } while (true);
    }

}
