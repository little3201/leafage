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

import org.jspecify.annotations.Nullable;
import org.springframework.cglib.beans.BeanCopier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import top.leafage.auth.identity.domain.Role;
import top.leafage.auth.identity.domain.User;
import top.leafage.auth.identity.domain.dto.UserDTO;
import top.leafage.auth.identity.domain.vo.RoleVO;
import top.leafage.auth.identity.domain.vo.UserVO;
import top.leafage.auth.identity.repository.RoleRepository;
import top.leafage.auth.identity.repository.UserRepository;
import top.leafage.auth.identity.service.UserService;
import top.leafage.common.logging.annotation.OperationLog;

import java.util.*;
import java.util.stream.Collectors;

import static org.springframework.data.relational.core.query.Query.query;
import static top.leafage.common.core.constants.GlobalConstant.ID_MUST_NOT_BE_NULL;

/**
 * user service impl.
 *
 * @author wq li
 */
@OperationLog("users")
@Service
public class UserServiceImpl implements UserService {

    private static final BeanCopier copier = BeanCopier.create(UserDTO.class, User.class, false);
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final AuthoritySyncService authoritySyncService;
    private final JdbcAggregateTemplate jdbcAggregateTemplate;

    /**
     * Constructor for UserServiceImpl.
     *
     * @param userRepository a {@link UserRepository} object
     */
    public UserServiceImpl(UserRepository userRepository, RoleRepository roleRepository,
                           AuthoritySyncService authoritySyncService,
                           JdbcAggregateTemplate jdbcAggregateTemplate) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.authoritySyncService = authoritySyncService;
        this.jdbcAggregateTemplate = jdbcAggregateTemplate;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<UserVO> retrieve(int page, int size, String sortBy, boolean descending, String filters) {
        Pageable pageable = pageable(page, size, sortBy, descending);
        Criteria criteria = buildCriteria(filters, User.class);

        List<User> users = jdbcAggregateTemplate.findAll(
                query(criteria).with(pageable),
                User.class
        );

        Set<Long> roleIds = users.stream()
                .filter(user -> user.getRoles() != null)
                .flatMap(user -> user.getRoles().stream())
                .map(userRole -> userRole.getRoleId().getId())
                .collect(Collectors.toSet());

        Map<Long, RoleVO> roleMap = roleRepository.findAllById(roleIds).stream()
                .collect(Collectors.toMap(Role::getId, RoleVO::from));

        List<UserVO> voList = users.stream()
                .map(user -> UserVO.from(
                        user,
                        user.getRoles() == null ? List.of() :
                                user.getRoles().stream()
                                        .map(userRole -> roleMap.get(userRole.getRoleId().getId()))
                                        .filter(Objects::nonNull)
                                        .toList(),
                        true
                ))
                .toList();
        return new PageImpl<>(voList, pageable, jdbcAggregateTemplate.count(query(criteria), User.class));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public UserVO fetch(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);

        return userRepository.findById(id)
                .map(entity -> UserVO.from(entity, rolesOf(entity), false))
                .orElseThrow(() -> new NoSuchElementException("user not found: " + id));
    }

    @Transactional
    @Override
    public boolean enable(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);
        if (!userRepository.existsById(id)) {
            throw new NoSuchElementException("user not found: " + id);
        }
        return userRepository.updateEnabledById(id, Boolean.TRUE) > 0;
    }

    @Transactional
    @Override
    public boolean disable(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);
        if (!userRepository.existsById(id)) {
            throw new NoSuchElementException("user not found: " + id);
        }
        return userRepository.updateEnabledById(id, Boolean.FALSE) > 0;
    }

    @Override
    public @Nullable UserVO fetch() {
        return userRepository.findCurrentUser()
                .map(user -> UserVO.from(user, rolesOf(user), false))
                .orElse(null);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public UserVO create(UserDTO dto) {
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("username already exists: " + dto.getUsername());
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("username already exists: " + dto.getUsername());
        }
        User entity = userRepository.save(UserDTO.toEntity(dto, "{noop}123456"));
        return UserVO.from(entity);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public UserVO modify(Long id, UserDTO dto) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);

        User existing = userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("user not found: " + id));

        if (!existing.getUsername().equals(dto.getUsername()) &&
                userRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("username already exists: " + dto.getUsername());
        }
        if (!existing.getEmail().equals(dto.getEmail()) &&
                userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("email already exists: " + dto.getEmail());
        }

        copier.copy(dto, existing, null);
        User entity = userRepository.save(existing);
        return UserVO.from(entity, rolesOf(entity), true);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public void remove(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);
        if (!userRepository.existsById(id)) {
            throw new NoSuchElementException("user not found: " + id);
        }
        userRepository.deleteById(id);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public void addRoles(Long id, Set<Long> roleIds) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);

        User user = userRepository.findById(id).orElseThrow();
        Set<Long> existing = user.getRoles() == null ? Set.of()
                : user.getRoles().stream().map(userRole -> userRole.getRoleId().getId()).collect(Collectors.toSet());

        Set<Long> collect = roleIds.stream().filter(roleId -> !existing.contains(roleId)).collect(Collectors.toSet());
        if (collect.isEmpty()) {
            return;
        }
        roleRepository.findAllById(collect).forEach(user::addRole);
        authoritySyncService.refreshUser(user);
    }

    @Override
    public List<RoleVO> roles(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("user not found: " + id));
        return rolesOf(user);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public void removeRoles(Long id, Set<Long> roleIds) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("user not found: " + id));
        roleRepository.findAllById(roleIds).forEach(user::removeRole);
        authoritySyncService.refreshUser(user);
    }

    private List<RoleVO> rolesOf(User user) {
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            return List.of();
        }
        Set<Long> roleIds = user.getRoles().stream()
                .map(userRole -> userRole.getRoleId().getId())
                .collect(Collectors.toSet());
        List<RoleVO> roles = new ArrayList<>(roleIds.size());
        roleRepository.findAllById(roleIds).forEach(role -> roles.add(RoleVO.from(role)));
        return roles;
    }

}
