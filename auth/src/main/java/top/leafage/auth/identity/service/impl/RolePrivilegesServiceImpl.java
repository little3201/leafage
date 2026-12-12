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
import org.springframework.util.StringUtils;
import top.leafage.auth.identity.domain.GroupAuthorities;
import top.leafage.auth.identity.domain.RolePrivilegeActions;
import top.leafage.auth.identity.domain.RolePrivileges;
import top.leafage.auth.identity.repository.GroupRepository;
import top.leafage.auth.identity.repository.PrivilegeRepository;
import top.leafage.auth.identity.repository.RolePrivilegesRepository;
import top.leafage.auth.identity.service.RolePrivilegesService;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static top.leafage.common.core.constants.GlobalConstant._MUST_NOT_BE_NULL;


/**
 * role privileges service impl.
 *
 * @author wq li
 */
@Service
public class RolePrivilegesServiceImpl implements RolePrivilegesService {

    private final RolePrivilegesRepository rolePrivilegesRepository;
    private final GroupRepository groupRepository;
    private final PrivilegeRepository privilegeRepository;

    /**
     * Constructor for RolePrivilegesServiceImpl.
     *
     * @param rolePrivilegesRepository a {@link RolePrivilegesRepository} object
     */
    public RolePrivilegesServiceImpl(RolePrivilegesRepository rolePrivilegesRepository, GroupRepository groupRepository,
                                     PrivilegeRepository privilegeRepository) {
        this.rolePrivilegesRepository = rolePrivilegesRepository;
        this.groupRepository = groupRepository;
        this.privilegeRepository = privilegeRepository;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<RolePrivileges> privileges(Long roleId) {
        Assert.notNull(roleId, String.format(_MUST_NOT_BE_NULL, "roleId"));

        return rolePrivilegesRepository.findAllByRoleId(roleId);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<RolePrivileges> roles(Long privilegeId) {
        Assert.notNull(privilegeId, String.format(_MUST_NOT_BE_NULL, "privilegeId"));

        return rolePrivilegesRepository.findAllByPrivilegeId(privilegeId);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public RolePrivileges relation(Long roleId, Long privilegeId, String action) {
        Assert.notNull(roleId, String.format(_MUST_NOT_BE_NULL, "roleId"));
        Assert.notNull(privilegeId, String.format(_MUST_NOT_BE_NULL, "privilegeId"));

        RolePrivileges rolePrivilege = new RolePrivileges(roleId, privilegeId,
                StringUtils.hasText(action) ? Set.of(new RolePrivilegeActions(action)) : Collections.emptySet());

        privilegeRepository.findById(privilegeId).ifPresent(privilege ->
                addGroupAuthority(roleId, privilege.getName(),
                        StringUtils.hasText(action) ? Set.of("", action) : Set.of("")));
        // 保存并立即刷新
        return rolePrivilegesRepository.save(rolePrivilege);
    }

    @Transactional
    @Override
    public void removeRelation(Long roleId, Long privilegeId, String action) {
        Assert.notNull(roleId, String.format(_MUST_NOT_BE_NULL, "roleId"));
        Assert.notNull(privilegeId, String.format(_MUST_NOT_BE_NULL, "privilegeId"));

        rolePrivilegesRepository.findByRoleIdAndPrivilegeId(roleId, privilegeId)
                .ifPresent(rolePrivilege -> {
                    // actions为空，删除菜单
                    if (!StringUtils.hasText(action)) {
                        rolePrivilegesRepository.deleteById(rolePrivilege.getId());
                    }
                    privilegeRepository.findById(privilegeId).ifPresent(privilege ->
                            removeGroupAuthority(roleId, privilege.getName(), action));
                });
    }

    private void addGroupAuthority(Long roleId, String privilegeName, Set<String> actions) {
        groupRepository.findAllByRoleId(roleId).forEach(group -> {
            if (group.getAuthorities() == null) {
                group.setAuthorities(new HashSet<>());
            }
            actions.stream()
                    .map(action -> action.isBlank() ? privilegeName : privilegeName + ":" + action)
                    .filter(authority -> group.getAuthorities().stream()
                            .noneMatch(existing -> authority.equals(existing.getAuthority())))
                    .forEach(authority -> group.getAuthorities().add(new GroupAuthorities(authority)));
            groupRepository.save(group);
        });
    }

    private void removeGroupAuthority(Long roleId, String name, String action) {
        groupRepository.findAllByRoleId(roleId).forEach(group -> {
            if (group.getAuthorities() == null) {
                return;
            }
            if (StringUtils.hasText(action)) {
                String target = name + ":" + action;
                group.getAuthorities().removeIf(existing -> target.equals(existing.getAuthority()));
            } else {
                String prefix = name + ":";
                group.getAuthorities().removeIf(existing -> {
                    String authority = existing.getAuthority();
                    return name.equals(authority) || authority.startsWith(prefix);
                });
            }
            groupRepository.save(group);
        });
    }

}
