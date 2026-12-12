/*
 *
 *  * Copyright(c) 2019-present the original author or authors.
 *  *
 *  * Licensed under the Apache License, Version 2.0 (the "License");
 *  * you may not use this file except in compliance with the License.
 *  * You may obtain a copy of the License at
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
import top.leafage.auth.identity.domain.GroupRoles;
import top.leafage.auth.identity.repository.GroupRolesRepository;
import top.leafage.auth.identity.service.GroupRolesService;

import java.util.List;
import java.util.Objects;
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

    private final GroupRolesRepository groupRolesRepository;

    /**
     * Constructor for GroupMembersServiceImpl.
     *
     * @param groupRolesRepository a {@link GroupRolesRepository} object
     */
    public GroupRolesServiceImpl(GroupRolesRepository groupRolesRepository) {
        this.groupRolesRepository = groupRolesRepository;
    }

    @Override
    public List<GroupRoles> roles(Long groupId) {
        Assert.notNull(groupId, String.format(_MUST_NOT_BE_NULL, "groupId"));

        return groupRolesRepository.findAllByGroupId(AggregateReference.to(groupId));
    }

    @Override
    public List<GroupRoles> groups(Long roleId) {
        Assert.notNull(roleId, String.format(_MUST_NOT_BE_NULL, "roleId"));

        return groupRolesRepository.findAllByRoleId(AggregateReference.to(roleId));
    }

    @Transactional
    @Override
    public List<GroupRoles> relation(Long groupId, Set<Long> roleIds) {
        Assert.notNull(groupId, String.format(_MUST_NOT_BE_NULL, "groupId"));
        List<GroupRoles> groupRoles = roleIds.stream().map(roleId -> {
            GroupRoles groupRole = new GroupRoles();
            groupRole.setRoleId(AggregateReference.to(roleId));
            return groupRole;
        }).toList();
        return groupRolesRepository.saveAll(groupRoles);
    }

    @Transactional
    @Override
    public void removeRelation(Long groupId, Set<Long> roleIds) {
        Assert.notNull(groupId, String.format(_MUST_NOT_BE_NULL, "groupId"));
        Assert.notEmpty(roleIds, String.format(_MUST_NOT_BE_EMPTY, "roleIds"));

        List<GroupRoles> groupRoles = groupRolesRepository.findAllByGroupId(AggregateReference.to(groupId));
        List<Long> filteredIds = groupRoles.stream()
                .filter(groupRole -> roleIds.contains(groupRole.getRoleId().getId()))
                .map(GroupRoles::getId)
                .filter(Objects::nonNull).toList();
        groupRolesRepository.deleteAllById(filteredIds);
    }
}
