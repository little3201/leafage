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
import top.leafage.auth.identity.domain.Group;
import top.leafage.auth.identity.domain.GroupAuthorities;
import top.leafage.auth.identity.domain.GroupPrivilegeActions;
import top.leafage.auth.identity.domain.GroupPrivileges;
import top.leafage.auth.identity.repository.GroupPrivilegesRepository;
import top.leafage.auth.identity.repository.GroupRepository;
import top.leafage.auth.identity.repository.PrivilegeRepository;
import top.leafage.auth.identity.service.GroupPrivilegesService;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

import static top.leafage.common.core.constants.GlobalConstant._MUST_NOT_BE_NULL;


@Service
public class GroupPrivilegesServiceImpl implements GroupPrivilegesService {

    private final GroupRepository groupRepository;
    private final GroupPrivilegesRepository groupPrivilegesRepository;
    private final PrivilegeRepository privilegeRepository;

    public GroupPrivilegesServiceImpl(GroupRepository groupRepository, GroupPrivilegesRepository groupPrivilegesRepository,
                                      PrivilegeRepository privilegeRepository) {
        this.groupRepository = groupRepository;
        this.groupPrivilegesRepository = groupPrivilegesRepository;
        this.privilegeRepository = privilegeRepository;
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

        GroupPrivileges groupPrivilege = new GroupPrivileges(groupId, privilegeId,
                StringUtils.hasText(action) ? Set.of(new GroupPrivilegeActions(action)) : Collections.emptySet());

        privilegeRepository.findById(privilegeId).ifPresent(privilege ->
                addGroupAuthority(groupId, privilege.getName(),
                        StringUtils.hasText(action) ? Set.of("", action) : Set.of("")));
        // 保存并立即刷新
        return groupPrivilegesRepository.save(groupPrivilege);
    }

    @Transactional
    @Override
    public void removeRelation(Long groupId, Long privilegeId, String action) {
        groupPrivilegesRepository.findByGroupIdAndPrivilegeId(groupId, privilegeId)
                .ifPresent(groupPrivilege -> {
                    // actions为空，删除菜单
                    if (!StringUtils.hasText(action)) {
                        assert groupPrivilege.getId() != null;
                        groupPrivilegesRepository.deleteById(groupPrivilege.getId());
                    }
                    privilegeRepository.findById(privilegeId).ifPresent(privilege ->
                            removeGroupAuthority(groupId, privilege.getName(), action));
                });
    }

    private void addGroupAuthority(Long groupId, String privilegeName, Set<String> actions) {
        Group group = groupRepository.findById(groupId)
                .orElseThrow(() -> new NoSuchElementException("group not found: " + groupId));
        if (group.getAuthorities() == null) {
            group.setAuthorities(new HashSet<>());
        }
        actions.stream()
                .map(action -> action.isBlank() ? privilegeName : privilegeName + ":" + action)
                .filter(authority -> group.getAuthorities().stream()
                        .noneMatch(existing -> authority.equals(existing.getAuthority())))
                .forEach(authority -> group.getAuthorities().add(new GroupAuthorities(authority)));
        groupRepository.save(group);
    }

    private void removeGroupAuthority(Long groupId, String name, String action) {
        Group group = groupRepository.findById(groupId).orElse(null);
        if (group == null || group.getAuthorities() == null) {
            return;
        }

        if (StringUtils.hasText(action)) {
            // 移除单个 action 授权
            String target = name + ":" + action;
            group.getAuthorities().removeIf(existing -> target.equals(existing.getAuthority()));
        } else {
            // 移除菜单本身 + 所有以 name: 开头的 action 授权
            String prefix = name + ":";
            group.getAuthorities().removeIf(existing -> {
                String authority = existing.getAuthority();
                return name.equals(authority) || authority.startsWith(prefix);
            });
        }

        groupRepository.save(group);
    }

}
