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

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import top.leafage.auth.identity.domain.Group;
import top.leafage.auth.identity.domain.GroupMember;
import top.leafage.auth.identity.domain.GroupPrivilege;
import top.leafage.auth.identity.domain.GroupPrivilegeAction;
import top.leafage.auth.identity.domain.Privilege;
import top.leafage.auth.identity.domain.PrivilegeAction;
import top.leafage.auth.identity.domain.Role;
import top.leafage.auth.identity.domain.User;
import top.leafage.auth.identity.domain.dto.GroupDTO;
import top.leafage.auth.identity.domain.dto.PrivilegeActionsDTO;
import top.leafage.auth.identity.domain.vo.GroupVO;
import top.leafage.auth.identity.domain.vo.PrivilegeActionsVO;
import top.leafage.auth.identity.domain.vo.RoleVO;
import top.leafage.auth.identity.domain.vo.UserVO;
import top.leafage.auth.identity.repository.GroupRepository;
import top.leafage.auth.identity.repository.PrivilegeRepository;
import top.leafage.auth.identity.repository.RoleRepository;
import top.leafage.auth.identity.repository.UserRepository;
import top.leafage.auth.identity.service.GroupService;
import top.leafage.common.data.core.domain.TreeNode;
import top.leafage.common.logging.annotation.OperationLog;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.springframework.data.relational.core.query.Query.query;
import static top.leafage.common.core.constants.GlobalConstant.*;
import static top.leafage.common.data.core.converter.AbstractTreeNodeConverter.buildTree;


/**
 * group service impl.
 *
 * @author wq li
 */
@OperationLog("groups")
@Service
public class GroupServiceImpl implements GroupService {

    private final GroupRepository groupRepository;
    private final PrivilegeRepository privilegeRepository;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AuthoritySyncService authoritySyncService;
    private final JdbcAggregateTemplate jdbcAggregateTemplate;

    public GroupServiceImpl(GroupRepository groupRepository, PrivilegeRepository privilegeRepository,
                            UserRepository userRepository, RoleRepository roleRepository,
                            AuthoritySyncService authoritySyncService,
                            JdbcAggregateTemplate jdbcAggregateTemplate) {
        this.groupRepository = groupRepository;
        this.privilegeRepository = privilegeRepository;
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.authoritySyncService = authoritySyncService;
        this.jdbcAggregateTemplate = jdbcAggregateTemplate;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<GroupVO> retrieve(int page, int size, String sortBy, boolean descending, String filters) {
        Pageable pageable = pageable(page, size, sortBy, descending);
        Criteria criteria = buildCriteria(filters, Group.class);
        if (!StringUtils.hasText(filters) || !filters.contains("superiorId")) {
            criteria = criteria.and("superior_id").isNull();
        }

        List<GroupVO> voList = jdbcAggregateTemplate.findAll(query(criteria).with(pageable), Group.class)
                .stream().map(GroupVO::from)
                .toList();
        return new PageImpl<>(voList, pageable, jdbcAggregateTemplate.count(query(criteria), Group.class));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<TreeNode<Long>> tree() {
        List<Group> groups = groupRepository.findAll();
        if (CollectionUtils.isEmpty(groups)) {
            return Collections.emptyList();
        }
        List<TreeNode<Long>> nodes = groups.stream()
                .map(group -> TreeNode.withId(group.getId())
                        .name(group.getName())
                        .superiorId(group.getSuperiorId() == null ? null : group.getSuperiorId().getId())
                        .build())
                .toList();
        return buildTree(nodes);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public GroupVO fetch(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);

        return groupRepository.findById(id)
                .map(GroupVO::from)
                .orElseThrow(() -> new NoSuchElementException("group not found: " + id));
    }

    @Transactional
    @Override
    public boolean enable(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);
        if (!groupRepository.existsById(id)) {
            throw new NoSuchElementException("group not found: " + id);
        }
        return groupRepository.enableById(id) > 0;
    }

    @Transactional
    @Override
    public boolean disable(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);
        if (!groupRepository.existsById(id)) {
            throw new NoSuchElementException("group not found: " + id);
        }
        return groupRepository.disableById(id) > 0;
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public GroupVO create(GroupDTO dto) {
        if (groupRepository.existsByName(dto.getName())) {
            throw new IllegalArgumentException("name already exists: " + dto.getName());
        }
        Group entity = groupRepository.save(GroupDTO.toEntity(dto));
        return GroupVO.from(entity);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public GroupVO modify(Long id, GroupDTO dto) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);

        Group existing = groupRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("group not found: " + id));
        if (!existing.getName().equals(dto.getName()) &&
                groupRepository.existsByName(dto.getName())) {
            throw new IllegalArgumentException("name already exists: " + dto.getName());
        }

        dto.applyTo(existing);
        Group entity = groupRepository.save(existing);
        return GroupVO.from(entity);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public void remove(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);
        if (!groupRepository.existsById(id)) {
            throw new NoSuchElementException("group not found: " + id);
        }
        groupRepository.deleteById(id);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public void addMembers(Long id, Set<String> usernames) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);
        Assert.notEmpty(usernames, String.format(_MUST_NOT_BE_EMPTY,"usernames"));

        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("group not found: " + id));
        Set<String> existing = group.getMembers() == null ? Set.of()
                : group.getMembers().stream().map(GroupMember::getUsername).collect(Collectors.toSet());
        Set<String> toAdd = usernames.stream()
                .filter(username -> !existing.contains(username))
                .collect(Collectors.toSet());
        if (toAdd.isEmpty()) {
            return;
        }
        userRepository.findAllByUsernameIn(toAdd).forEach(group::addMember);
        groupRepository.save(group);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<UserVO> members(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);

        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("group not found: " + id));
        Set<String> usernames = group.getMembers() == null ? Set.of()
                : group.getMembers().stream().map(GroupMember::getUsername).collect(Collectors.toSet());
        if (usernames.isEmpty()) {
            return List.of();
        }
        Map<String, User> users = userRepository.findAllByUsernameIn(usernames).stream()
                .collect(Collectors.toMap(User::getUsername, Function.identity()));
        return usernames.stream()
                .map(users::get)
                .filter(Objects::nonNull)
                .map(user -> UserVO.from(user, false))
                .toList();
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public void removeMembers(Long id, Set<String> usernames) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);

        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("group not found: " + id));
        if (group.getMembers() != null) {
            group.getMembers().removeIf(member -> usernames.contains(member.getUsername()));
            groupRepository.save(group);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public void addRoles(Long id, Set<Long> roleIds) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);
        Assert.notEmpty(roleIds, String.format(_MUST_NOT_BE_EMPTY,"roleIds"));

        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("group not found: " + id));
        Set<Long> existing = group.getRoles() == null ? Set.of()
                : group.getRoles().stream().map(groupRole -> groupRole.getRoleId().getId()).collect(Collectors.toSet());
        Set<Long> toAdd = roleIds.stream()
                .filter(roleId -> !existing.contains(roleId))
                .collect(Collectors.toSet());
        if (toAdd.isEmpty()) {
            return;
        }
        roleRepository.findAllById(toAdd).forEach(group::addRole);
        authoritySyncService.refreshGroup(group);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<RoleVO> roles(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);

        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("group not found: " + id));
        Set<Long> roleIds = group.getRoles() == null ? Set.of()
                : group.getRoles().stream().map(groupRole -> groupRole.getRoleId().getId()).collect(Collectors.toSet());
        if (roleIds.isEmpty()) {
            return List.of();
        }
        List<Role> roles = new ArrayList<>(roleIds.size());
        roleRepository.findAllById(roleIds).forEach(roles::add);
        return roles.stream().map(RoleVO::from).toList();
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public void removeRoles(Long id, Set<Long> roleIds) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);

        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("group not found: " + id));
        if (group.getRoles() != null) {
            group.getRoles().removeIf(groupRole -> roleIds.contains(groupRole.getRoleId().getId()));
            authoritySyncService.refreshGroup(group);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public void authorize(Long id, Collection<PrivilegeActionsDTO> dtos) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);

        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("group not found: " + id));

        Set<Long> privilegeIds = dtos.stream()
                .map(PrivilegeActionsDTO::getPrivilegeId)
                .collect(Collectors.toSet());
        Map<Long, Privilege> privileges = privilegeRepository.findAllById(privilegeIds)
                .stream()
                .collect(Collectors.toMap(Privilege::getId, Function.identity()));
        if (privileges.size() != privilegeIds.size()) {
            throw new IllegalArgumentException("Invalid privilege");
        }

        if (group.getGroupPrivileges() == null) {
            group.setGroupPrivileges(new HashSet<>());
        }
        Map<Long, GroupPrivilege> existing = group.getGroupPrivileges().stream()
                .collect(Collectors.toMap(item -> item.getPrivilegeId().getId(), Function.identity()));
        Set<Long> toKeep = new HashSet<>();

        for (PrivilegeActionsDTO dto : dtos) {
            Privilege privilege = privileges.get(dto.getPrivilegeId());
            Set<String> actions = dto.getActions() == null ? Set.of() : dto.getActions();
            Set<String> allowed = privilege.getActions() == null ? Set.of()
                    : privilege.getActions().stream().map(PrivilegeAction::getAction).collect(Collectors.toSet());
            if (!allowed.containsAll(actions)) {
                throw new IllegalArgumentException("Invalid action: " + actions);
            }

            GroupPrivilege groupPrivilege = existing.get(dto.getPrivilegeId());
            if (groupPrivilege != null) {
                groupPrivilege.updateActions(actions);
            } else {
                groupPrivilege = new GroupPrivilege(dto.getPrivilegeId(), actions);
                group.getGroupPrivileges().add(groupPrivilege);
            }
            toKeep.add(dto.getPrivilegeId());
        }

        group.getGroupPrivileges().removeIf(item -> !toKeep.contains(item.getPrivilegeId().getId()));
        authoritySyncService.refreshGroup(group);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<PrivilegeActionsVO> privileges(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);

        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("group not found: " + id));
        if (group.getGroupPrivileges() == null) {
            return List.of();
        }
        return group.getGroupPrivileges().stream().map(PrivilegeActionsVO::from).toList();
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public void removePrivilege(Long id, Long privilegeId, String action) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);
        Assert.notNull(privilegeId, String.format(_MUST_NOT_BE_NULL, "privilegeId"));

        Group group = groupRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("group not found: " + id));
        if (group.getGroupPrivileges() == null) {
            return;
        }

        if (StringUtils.hasText(action)) {
            Privilege privilege = privilegeRepository.findById(privilegeId)
                    .orElseThrow(() -> new NoSuchElementException("privilege not found: " + privilegeId));
            boolean valid = privilege.getActions() != null && privilege.getActions().stream()
                    .anyMatch(item -> action.equals(item.getAction()));
            if (!valid) {
                throw new IllegalArgumentException("Invalid action: " + action);
            }
            group.getGroupPrivileges().stream()
                    .filter(item -> privilegeId.equals(item.getPrivilegeId().getId()))
                    .findFirst()
                    .ifPresent(item -> {
                        Set<GroupPrivilegeAction> actions = item.getActions() == null
                                ? new HashSet<>() : new HashSet<>(item.getActions());
                        actions.removeIf(existing -> action.equals(existing.getAction()));
                        item.setActions(actions);
                    });
        } else {
            group.getGroupPrivileges().removeIf(item -> privilegeId.equals(item.getPrivilegeId().getId()));
        }
        authoritySyncService.refreshGroup(group);
    }
}
