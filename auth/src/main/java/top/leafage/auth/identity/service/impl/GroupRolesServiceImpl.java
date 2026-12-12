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

import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import top.leafage.auth.identity.domain.Group;
import top.leafage.auth.identity.domain.GroupRoles;
import top.leafage.auth.identity.repository.GroupRepository;
import top.leafage.auth.identity.service.GroupRolesService;

import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

import static top.leafage.common.core.constants.GlobalConstant._MUST_NOT_BE_EMPTY;
import static top.leafage.common.core.constants.GlobalConstant._MUST_NOT_BE_NULL;


/**
 * group roles service impl.
 *
 * @author wq li
 */
@Service
public class GroupRolesServiceImpl implements GroupRolesService {

    private final GroupRepository groupRepository;
    private final UserAuthoritySyncService authoritySyncService;

    /**
     * Constructor for GroupRolesServiceImpl.
     *
     * @param groupRepository a {@link GroupRepository} object
     */
    public GroupRolesServiceImpl(GroupRepository groupRepository, UserAuthoritySyncService authoritySyncService) {
        this.groupRepository = groupRepository;
        this.authoritySyncService = authoritySyncService;
    }

    @Override
    public List<GroupRoles> roles(Long groupId) {
        Assert.notNull(groupId, String.format(_MUST_NOT_BE_NULL, "groupId"));

        return groupRepository.findById(groupId)
                .map(group -> group.getRoles() == null ? List.<GroupRoles>of() : List.copyOf(group.getRoles()))
                .orElse(List.of());
    }

    @Transactional
    @Override
    public List<GroupRoles> relation(Long groupId, Set<Long> roleIds) {
        Assert.notNull(groupId, String.format(_MUST_NOT_BE_NULL, "groupId"));
        Assert.notEmpty(roleIds, String.format(_MUST_NOT_BE_EMPTY, "roleIds"));

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new NoSuchElementException("group not found: " + groupId));
        if (group.getRoles() == null) {
            group.setRoles(new HashSet<>());
        }
        roleIds.forEach(roleId -> {
            boolean exists = group.getRoles().stream()
                    .anyMatch(groupRole -> roleId.equals(groupRole.getRoleId().getId()));
            if (!exists) {
                group.getRoles().add(new GroupRoles(AggregateReference.to(roleId)));
            }
        });
        Group saved = groupRepository.save(group);
        authoritySyncService.refreshGroup(groupId);
        return saved.getRoles() == null ? List.of() : List.copyOf(saved.getRoles());
    }

    @Transactional
    @Override
    public void removeRelation(Long groupId, Set<Long> roleIds) {
        Assert.notNull(groupId, String.format(_MUST_NOT_BE_NULL, "groupId"));
        Assert.notEmpty(roleIds, String.format(_MUST_NOT_BE_EMPTY, "roleIds"));

        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new NoSuchElementException("group not found: " + groupId));
        if (group.getRoles() != null) {
            group.getRoles().removeIf(groupRole -> roleIds.contains(groupRole.getRoleId().getId()));
            groupRepository.save(group);
            authoritySyncService.refreshGroup(groupId);
        }
    }
}
