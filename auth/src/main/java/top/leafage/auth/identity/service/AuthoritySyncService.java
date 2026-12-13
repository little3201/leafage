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
 */
package top.leafage.auth.identity.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import top.leafage.auth.identity.domain.Group;
import top.leafage.auth.identity.domain.Privilege;
import top.leafage.auth.identity.domain.Role;
import top.leafage.auth.identity.domain.User;
import top.leafage.auth.identity.repository.GroupPrivilegeRepository;
import top.leafage.auth.identity.repository.GroupRepository;
import top.leafage.auth.identity.repository.RolePrivilegeRepository;
import top.leafage.auth.identity.repository.UserRepository;

/**
 * Rebuilds the denormalized authorities after role, privilege or group changes.
 *
 * @author wq li
 */
@Service
public class AuthoritySyncService {

    private final UserRepository userRepository;
    private final GroupRepository groupRepository;
    private final RolePrivilegeRepository rolePrivilegeRepository;
    private final GroupPrivilegeRepository groupPrivilegeRepository;

    /**
     * Constructor for AuthoritySyncService.
     *
     * @param userRepository           a {@link UserRepository} object
     * @param groupRepository          a {@link GroupRepository} object
     * @param rolePrivilegeRepository  a {@link RolePrivilegeRepository} object
     * @param groupPrivilegeRepository a {@link GroupPrivilegeRepository} object
     */
    public AuthoritySyncService(UserRepository userRepository, GroupRepository groupRepository,
                                RolePrivilegeRepository rolePrivilegeRepository,
                                GroupPrivilegeRepository groupPrivilegeRepository) {
        this.userRepository = userRepository;
        this.groupRepository = groupRepository;
        this.rolePrivilegeRepository = rolePrivilegeRepository;
        this.groupPrivilegeRepository = groupPrivilegeRepository;
    }

    /**
     * Rebuild authorities for users and groups that reference the role.
     *
     * @param role the role
     */
    @Transactional
    public void syncRole(Role role) {
        userRepository.findDisctinctByRolesContaining(role).forEach(User::syncAuthorities);
        groupRepository.findDisctinctByRolesContaining(role).forEach(Group::syncAuthorities);
    }

    /**
     * Rebuild authorities for every role and group that reference the privilege.
     *
     * @param privilege the privilege
     */
    @Transactional
    public void syncPrivilege(Privilege privilege) {
        rolePrivilegeRepository.findRolesByPrivilegeId(privilege.getId())
                .forEach(this::syncRole);
        groupPrivilegeRepository.findGroupsByPrivilegeId(privilege.getId())
                .forEach(Group::syncAuthorities);
    }

    /**
     * Rebuild authorities for all users and groups.
     */
    @Transactional
    public void syncAll() {
        userRepository.findAll().forEach(User::syncAuthorities);
        groupRepository.findAll().forEach(Group::syncAuthorities);
    }

}
