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

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;
import top.leafage.auth.identity.domain.*;
import top.leafage.auth.identity.repository.*;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import static top.leafage.common.core.constants.GlobalConstant._MUST_NOT_BE_NULL;

/**
 * 将用户角色、组权限、组角色权限展开并同步到 authorities / group_authorities。
 *
 * @author wq li
 */
@Service
public class UserAuthoritySyncService {

    private final UserRepository userRepository;
    private final GroupRepository groupRepository;
    private final RolePrivilegesRepository rolePrivilegesRepository;
    private final GroupPrivilegesRepository groupPrivilegesRepository;
    private final PrivilegeRepository privilegeRepository;
    private final JdbcTemplate jdbcTemplate;

    public UserAuthoritySyncService(UserRepository userRepository, GroupRepository groupRepository,
                                    RolePrivilegesRepository rolePrivilegesRepository,
                                    GroupPrivilegesRepository groupPrivilegesRepository,
                                    PrivilegeRepository privilegeRepository, JdbcTemplate jdbcTemplate) {
        this.userRepository = userRepository;
        this.groupRepository = groupRepository;
        this.rolePrivilegesRepository = rolePrivilegesRepository;
        this.groupPrivilegesRepository = groupPrivilegesRepository;
        this.privilegeRepository = privilegeRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * 保存用户角色并重算该用户的 authorities。
     *
     * @param user user aggregate
     */
    @Transactional
    public void refreshUser(User user) {
        userRepository.save(user);
        refreshAuthorities(user);
    }

    /**
     * 重算单个用户的 authorities，不保存用户本身。
     *
     * @param user user aggregate
     */
    @Transactional
    public void refreshAuthorities(User user) {
        Set<String> authorities = userAuthorities(user.getRoles());
        jdbcTemplate.update("DELETE FROM authorities WHERE username = ?", user.getUsername());
        authorities.forEach(authority -> jdbcTemplate.update(
                "INSERT INTO authorities (username, authority) VALUES (?, ?)", user.getUsername(), authority));
    }

    /**
     * 重算单个组的 group_authorities。
     *
     * @param group group aggregate
     */
    @Transactional
    public void refreshGroup(Group group) {
        Assert.notNull(group.getId(), String.format(_MUST_NOT_BE_NULL, "group id"));

        Set<String> authorities = new HashSet<>();
        groupPrivilegesRepository.findAllByGroupId(group.getId()).forEach(gp -> addGroupPrivilege(authorities, gp));
        if (group.getRoles() != null) {
            group.getRoles().forEach(groupRole -> addRolePrivileges(authorities, groupRole.getRoleId().getId()));
        }
        group.setAuthorities(authorities.stream().map(GroupAuthorities::new).collect(Collectors.toSet()));
        groupRepository.save(group);
    }

    /**
     * 重算单个组的 group_authorities。
     *
     * @param groupId group id
     */
    @Transactional
    public void refreshGroup(Long groupId) {
        Assert.notNull(groupId, String.format(_MUST_NOT_BE_NULL, "groupId"));

        groupRepository.findById(groupId).ifPresent(this::refreshGroup);
    }

    /**
     * 重算拥有该角色的用户和组。
     *
     * @param roleId role id
     */
    @Transactional
    public void refreshByRole(Long roleId) {
        Assert.notNull(roleId, String.format(_MUST_NOT_BE_NULL, "roleId"));

        userRepository.findAllByRoleId(roleId).forEach(this::refreshAuthorities);
        groupRepository.findAllByRoleId(roleId).forEach(this::refreshGroup);
    }

    /**
     * 全量重算，在权限名称变化、角色删除等场景使用。
     */
    @Transactional
    public void refreshAll() {
        userRepository.findAll().forEach(this::refreshAuthorities);
        groupRepository.findAll().forEach(this::refreshGroup);
    }

    private Set<String> userAuthorities(Set<UserRoles> roles) {
        Assert.notEmpty(roles, String.format(_MUST_NOT_BE_NULL, "roles"));

        Set<String> authorities = new HashSet<>();
        roles.forEach(userRole -> addRolePrivileges(authorities, userRole.getRoleId().getId()));
        return authorities;
    }

    private void addRolePrivileges(Set<String> authorities, Long roleId) {
        Assert.notEmpty(authorities, String.format(_MUST_NOT_BE_NULL, "authorities"));
        Assert.notNull(roleId, String.format(_MUST_NOT_BE_NULL, "roleId"));

        rolePrivilegesRepository.findAllByRoleId(roleId).forEach(rolePrivilege ->
                privilegeRepository.findById(rolePrivilege.getPrivilegeId().getId()).ifPresent(privilege -> {
                    authorities.add(privilege.getName());
                    if (rolePrivilege.getActions() != null) {
                        rolePrivilege.getActions().stream()
                                .map(RolePrivilegeActions::getAction)
                                .filter(StringUtils::hasText)
                                .forEach(action -> authorities.add(privilege.getName() + ":" + action));
                    }
                }));
    }

    private void addGroupPrivilege(Set<String> authorities, GroupPrivileges groupPrivilege) {
        privilegeRepository.findById(groupPrivilege.getPrivilegeId().getId()).ifPresent(privilege -> {
            authorities.add(privilege.getName());
            if (groupPrivilege.getActions() != null) {
                groupPrivilege.getActions().stream()
                        .map(GroupPrivilegeActions::getAction)
                        .filter(StringUtils::hasText)
                        .forEach(action -> authorities.add(privilege.getName() + ":" + action));
            }
        });
    }

}
