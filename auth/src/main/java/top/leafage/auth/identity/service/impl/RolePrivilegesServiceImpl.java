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
import top.leafage.auth.identity.domain.RolePrivilegeActions;
import top.leafage.auth.identity.domain.RolePrivileges;
import top.leafage.auth.identity.repository.RolePrivilegesRepository;
import top.leafage.auth.identity.service.RolePrivilegesService;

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
    private final UserAuthoritySyncService authoritySyncService;

    public RolePrivilegesServiceImpl(RolePrivilegesRepository rolePrivilegesRepository,
                                     UserAuthoritySyncService authoritySyncService) {
        this.rolePrivilegesRepository = rolePrivilegesRepository;
        this.authoritySyncService = authoritySyncService;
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
    public RolePrivileges authorize(Long roleId, Long privilegeId, String action) {
        Assert.notNull(roleId, String.format(_MUST_NOT_BE_NULL, "roleId"));
        Assert.notNull(privilegeId, String.format(_MUST_NOT_BE_NULL, "privilegeId"));

        RolePrivileges rolePrivilege = rolePrivilegesRepository.findByRoleIdAndPrivilegeId(roleId, privilegeId)
                .orElseGet(() -> new RolePrivileges(roleId, privilegeId, new HashSet<>()));
        Set<RolePrivilegeActions> actions = rolePrivilege.getActions() == null
                ? new HashSet<>() : new HashSet<>(rolePrivilege.getActions());
        if (StringUtils.hasText(action)
                && actions.stream().noneMatch(item -> action.equals(item.getAction()))) {
            actions.add(new RolePrivilegeActions(action));
        }
        rolePrivilege.setActions(actions);

        RolePrivileges saved = rolePrivilegesRepository.save(rolePrivilege);
        authoritySyncService.refreshByRole(roleId);
        return saved;
    }

    @Transactional
    @Override
    public void removeRelation(Long roleId, Long privilegeId, String action) {
        Assert.notNull(roleId, String.format(_MUST_NOT_BE_NULL, "roleId"));
        Assert.notNull(privilegeId, String.format(_MUST_NOT_BE_NULL, "privilegeId"));

        rolePrivilegesRepository.findByRoleIdAndPrivilegeId(roleId, privilegeId)
                .ifPresent(rolePrivilege -> {
                    if (!StringUtils.hasText(action)) {
                        rolePrivilegesRepository.deleteById(rolePrivilege.getId());
                    } else if (rolePrivilege.getActions() != null) {
                        Set<RolePrivilegeActions> actions = new HashSet<>(rolePrivilege.getActions());
                        actions.removeIf(item -> action.equals(item.getAction()));
                        rolePrivilege.setActions(actions);
                        rolePrivilegesRepository.save(rolePrivilege);
                    }
                    authoritySyncService.refreshByRole(roleId);
                });
    }

}
