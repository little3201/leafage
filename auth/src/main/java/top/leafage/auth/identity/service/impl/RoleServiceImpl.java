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
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import top.leafage.auth.identity.domain.Privilege;
import top.leafage.auth.identity.domain.PrivilegeAction;
import top.leafage.auth.identity.domain.Role;
import top.leafage.auth.identity.domain.RolePrivilege;
import top.leafage.auth.identity.domain.dto.PrivilegeActionsDTO;
import top.leafage.auth.identity.domain.dto.RoleDTO;
import top.leafage.auth.identity.domain.vo.PrivilegeActionsVO;
import top.leafage.auth.identity.domain.vo.RoleVO;
import top.leafage.auth.identity.repository.GroupRepository;
import top.leafage.auth.identity.repository.PrivilegeRepository;
import top.leafage.auth.identity.repository.RoleRepository;
import top.leafage.auth.identity.repository.UserRepository;
import top.leafage.auth.identity.service.RoleService;
import top.leafage.common.logging.annotation.OperationLog;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.springframework.data.relational.core.query.Query.query;
import static top.leafage.common.core.constants.GlobalConstant.ID_MUST_NOT_BE_NULL;

/**
 * role service impl.
 *
 * @author wq li
 */
@OperationLog("roles")
@Service
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final GroupRepository groupRepository;
    private final PrivilegeRepository privilegeRepository;
    private final UserAuthoritySyncService authoritySyncService;
    private final JdbcAggregateTemplate jdbcAggregateTemplate;

    public RoleServiceImpl(RoleRepository roleRepository, UserRepository userRepository,
                           GroupRepository groupRepository, PrivilegeRepository privilegeRepository,
                           UserAuthoritySyncService authoritySyncService,
                           JdbcAggregateTemplate jdbcAggregateTemplate) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.groupRepository = groupRepository;
        this.privilegeRepository = privilegeRepository;
        this.authoritySyncService = authoritySyncService;
        this.jdbcAggregateTemplate = jdbcAggregateTemplate;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<RoleVO> retrieve(int page, int size, String sortBy, boolean descending, String filters) {
        Pageable pageable = pageable(page, size, sortBy, descending);
        Criteria criteria = buildCriteria(filters, Role.class);

        List<RoleVO> voList = jdbcAggregateTemplate.findAll(query(criteria).with(pageable), Role.class)
                .stream().map(RoleVO::from)
                .toList();
        return new PageImpl<>(voList, pageable, jdbcAggregateTemplate.count(query(criteria), Role.class));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public RoleVO fetch(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);

        return roleRepository.findById(id)
                .map(RoleVO::from)
                .orElseThrow(() -> new NoSuchElementException("role not found: " + id));
    }

    @Transactional
    @Override
    public boolean enable(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);
        if (!roleRepository.existsById(id)) {
            throw new NoSuchElementException("role not found: " + id);
        }
        return roleRepository.enableById(id) > 0;
    }

    @Transactional
    @Override
    public boolean disable(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);
        if (!roleRepository.existsById(id)) {
            throw new NoSuchElementException("role not found: " + id);
        }
        return roleRepository.disableById(id) > 0;
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public RoleVO create(RoleDTO dto) {
        if (roleRepository.existsByName(dto.getName())) {
            throw new IllegalArgumentException("name already exists: " + dto.getName());
        }
        Role entity = roleRepository.save(RoleDTO.toEntity(dto));
        return RoleVO.from(entity);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public RoleVO modify(Long id, RoleDTO dto) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);

        Role existing = roleRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("role not found: " + id));
        if (!existing.getName().equals(dto.getName()) &&
                roleRepository.existsByName(dto.getName())) {
            throw new IllegalArgumentException("name already exists: " + dto.getName());
        }
        existing.setName(dto.getName());
        existing.setCode(dto.getCode());
        Role entity = roleRepository.save(existing);
        return RoleVO.from(entity);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public void remove(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);
        if (!roleRepository.existsById(id)) {
            throw new NoSuchElementException("role not found: " + id);
        }

        userRepository.findAllByRoleId(id).forEach(user -> {
            if (user.getRoles() != null &&
                    user.getRoles().removeIf(userRole -> id.equals(userRole.getRoleId().getId()))) {
                userRepository.save(user);
            }
        });
        groupRepository.findAllByRoleId(id).forEach(group -> {
            if (group.getRoles() != null &&
                    group.getRoles().removeIf(groupRole -> id.equals(groupRole.getRoleId().getId()))) {
                groupRepository.save(group);
            }
        });

        roleRepository.deleteById(id);
        authoritySyncService.refreshAll();
    }

    @Override
    @Transactional
    public void authorize(Long id, Collection<PrivilegeActionsDTO> dtos) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);

        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("role not found: " + id));

        Set<Long> privilegeIds = dtos.stream()
                .map(PrivilegeActionsDTO::getPrivilegeId)
                .collect(Collectors.toSet());
        Map<Long, Privilege> privileges = privilegeRepository.findAllById(privilegeIds)
                .stream()
                .collect(Collectors.toMap(Privilege::getId, Function.identity()));
        if (privileges.size() != privilegeIds.size()) {
            throw new IllegalArgumentException("Invalid privilege");
        }

        if (role.getRolePrivileges() == null) {
            role.setRolePrivileges(new HashSet<>());
        }
        Map<Long, RolePrivilege> existing = role.getRolePrivileges().stream()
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

            RolePrivilege rolePrivilege = existing.get(dto.getPrivilegeId());
            if (rolePrivilege != null) {
                rolePrivilege.updateActions(actions);
            } else {
                rolePrivilege = new RolePrivilege(dto.getPrivilegeId(), actions);
                role.getRolePrivileges().add(rolePrivilege);
            }
            toKeep.add(dto.getPrivilegeId());
        }

        role.getRolePrivileges().removeIf(item -> !toKeep.contains(item.getPrivilegeId().getId()));
        roleRepository.save(role);
        authoritySyncService.refreshByRole(role.getId());
    }

    @Override
    public List<PrivilegeActionsVO> privileges(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);

        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("role not found: " + id));
        if (role.getRolePrivileges() == null) {
            return List.of();
        }
        return role.getRolePrivileges().stream().map(PrivilegeActionsVO::from).toList();
    }
}
