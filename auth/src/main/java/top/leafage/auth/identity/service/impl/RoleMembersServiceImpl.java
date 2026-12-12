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

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import top.leafage.auth.identity.domain.Role;
import top.leafage.auth.identity.domain.RoleMembers;
import top.leafage.auth.identity.repository.RoleRepository;
import top.leafage.auth.identity.service.RoleMembersService;

import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

import static top.leafage.common.core.constants.GlobalConstant._MUST_NOT_BE_EMPTY;
import static top.leafage.common.core.constants.GlobalConstant._MUST_NOT_BE_NULL;


/**
 * role members service impl.
 *
 * @author wq li
 */
@Service
public class RoleMembersServiceImpl implements RoleMembersService {

    private final RoleRepository roleRepository;

    /**
     * Constructor for RoleMembersServiceImpl.
     *
     * @param roleRepository a {@link RoleRepository} object
     */
    public RoleMembersServiceImpl(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    public List<RoleMembers> members(Long roleId) {
        Assert.notNull(roleId, String.format(_MUST_NOT_BE_NULL, "roleId"));

        return roleRepository.findById(roleId)
                .map(role -> role.getMembers() == null ? List.<RoleMembers>of() : List.copyOf(role.getMembers()))
                .orElse(List.of());
    }

    @Transactional
    @Override
    public List<RoleMembers> relation(Long roleId, Set<String> usernames) {
        Assert.notNull(roleId, String.format(_MUST_NOT_BE_NULL, "roleId"));
        Assert.notEmpty(usernames, String.format(_MUST_NOT_BE_EMPTY, "usernames"));

        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new NoSuchElementException("role not found: " + roleId));
        if (role.getMembers() == null) {
            role.setMembers(new HashSet<>());
        }
        usernames.forEach(username -> {
            boolean exists = role.getMembers().stream()
                    .anyMatch(member -> username.equals(member.getUsername()));
            if (!exists) {
                role.getMembers().add(new RoleMembers(username));
            }
        });
        Role saved = roleRepository.save(role);
        return saved.getMembers() == null ? List.of() : List.copyOf(saved.getMembers());
    }

    @Transactional
    @Override
    public void removeRelation(Long roleId, Set<String> usernames) {
        Assert.notNull(roleId, String.format(_MUST_NOT_BE_NULL, "roleId"));
        Assert.notEmpty(usernames, String.format(_MUST_NOT_BE_EMPTY, "usernames"));

        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new NoSuchElementException("role not found: " + roleId));
        if (role.getMembers() != null) {
            role.getMembers().removeIf(member -> usernames.contains(member.getUsername()));
            roleRepository.save(role);
        }
    }
}
