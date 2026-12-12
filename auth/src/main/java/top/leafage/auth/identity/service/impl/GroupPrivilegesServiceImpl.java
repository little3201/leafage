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
import top.leafage.auth.identity.domain.GroupPrivilegeActions;
import top.leafage.auth.identity.domain.GroupPrivileges;
import top.leafage.auth.identity.repository.GroupPrivilegesRepository;
import top.leafage.auth.identity.service.GroupPrivilegesService;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static top.leafage.common.core.constants.GlobalConstant._MUST_NOT_BE_NULL;


@Service
public class GroupPrivilegesServiceImpl implements GroupPrivilegesService {

    private final GroupPrivilegesRepository groupPrivilegesRepository;
    private final UserAuthoritySyncService authoritySyncService;

    public GroupPrivilegesServiceImpl(GroupPrivilegesRepository groupPrivilegesRepository,
                                      UserAuthoritySyncService authoritySyncService) {
        this.groupPrivilegesRepository = groupPrivilegesRepository;
        this.authoritySyncService = authoritySyncService;
    }

    @Override
    public List<GroupPrivileges> privileges(Long groupId) {
        return groupPrivilegesRepository.findAllByGroupId(groupId);
    }

    @Override
    public List<GroupPrivileges> groups(Long privilegeId) {
        return groupPrivilegesRepository.findAllByPrivilegeId(privilegeId);
    }

    @Transactional
    @Override
    public GroupPrivileges relation(Long groupId, Long privilegeId, String action) {
        Assert.notNull(groupId, String.format(_MUST_NOT_BE_NULL, "groupId"));
        Assert.notNull(privilegeId, String.format(_MUST_NOT_BE_NULL, "privilegeId"));

        GroupPrivileges groupPrivilege = groupPrivilegesRepository
                .findByGroupIdAndPrivilegeId(groupId, privilegeId)
                .orElseGet(() -> new GroupPrivileges(groupId, privilegeId, new HashSet<>()));
        Set<GroupPrivilegeActions> actions = groupPrivilege.getActions() == null
                ? new HashSet<>() : new HashSet<>(groupPrivilege.getActions());
        if (StringUtils.hasText(action)
                && actions.stream().noneMatch(item -> action.equals(item.getAction()))) {
            actions.add(new GroupPrivilegeActions(action));
        }
        groupPrivilege.setActions(actions);

        GroupPrivileges saved = groupPrivilegesRepository.save(groupPrivilege);
        authoritySyncService.refreshGroup(groupId);
        return saved;
    }

    @Transactional
    @Override
    public void removeRelation(Long groupId, Long privilegeId, String action) {
        groupPrivilegesRepository.findByGroupIdAndPrivilegeId(groupId, privilegeId)
                .ifPresent(groupPrivilege -> {
                    if (!StringUtils.hasText(action)) {
                        assert groupPrivilege.getId() != null;
                        groupPrivilegesRepository.deleteById(groupPrivilege.getId());
                    } else if (groupPrivilege.getActions() != null) {
                        Set<GroupPrivilegeActions> actions = new HashSet<>(groupPrivilege.getActions());
                        actions.removeIf(item -> action.equals(item.getAction()));
                        groupPrivilege.setActions(actions);
                        groupPrivilegesRepository.save(groupPrivilege);
                    }
                    authoritySyncService.refreshGroup(groupId);
                });
    }

}
