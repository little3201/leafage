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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import top.leafage.auth.identity.domain.Group;
import top.leafage.auth.identity.domain.GroupAuthorities;
import top.leafage.auth.identity.domain.Privilege;
import top.leafage.auth.identity.domain.PrivilegeActions;
import top.leafage.auth.identity.domain.RolePrivilegeActions;
import top.leafage.auth.identity.domain.RolePrivileges;
import top.leafage.auth.identity.repository.GroupRepository;
import top.leafage.auth.identity.repository.PrivilegeRepository;
import top.leafage.auth.identity.repository.RolePrivilegesRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.when;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

/**
 * role privileges service test
 *
 * @author wq li
 **/
@ExtendWith(MockitoExtension.class)
class RolePrivilegeServiceImplTest {

    @Mock
    private PrivilegeRepository privilegeRepository;

    @Mock
    private RolePrivilegesRepository rolePrivilegesRepository;

    @Mock
    private GroupRepository groupRepository;

    @InjectMocks
    private RolePrivilegesServiceImpl rolePrivilegesService;

    private Group group;
    private Privilege privilege;
    private RolePrivileges rolePrivilege;

    @BeforeEach
    void setUp() {
        group = new Group("group", null);
        group.setAuthorities(new HashSet<>(Set.of(new GroupAuthorities("test"))));

        privilege = new Privilege();
        privilege.setName("name");
        privilege.setActions(Set.of(new PrivilegeActions("create")));

        rolePrivilege = new RolePrivileges(1L, 1L, Set.of(new RolePrivilegeActions("test")));
    }

    @Test
    void privileges() {
        when(rolePrivilegesRepository.findAllByRoleId(anyLong())).thenReturn(List.of(mock(RolePrivileges.class)));

        List<RolePrivileges> privileges = rolePrivilegesService.privileges(anyLong());
        assertEquals(1, privileges.size());
        verify(rolePrivilegesRepository).findAllByRoleId(anyLong());
    }

    @Test
    void roles() {
        when(rolePrivilegesRepository.findAllByPrivilegeId(anyLong())).thenReturn(List.of(mock(RolePrivileges.class)));

        List<RolePrivileges> roles = rolePrivilegesService.roles(anyLong());
        assertEquals(1, roles.size());
        verify(rolePrivilegesRepository).findAllByPrivilegeId(anyLong());
    }

    @Test
    void relation() {
        when(privilegeRepository.findById(anyLong())).thenReturn(Optional.of(privilege));
        when(groupRepository.findAllByRoleId(anyLong())).thenReturn(List.of(group));
        when(groupRepository.save(any(Group.class))).thenReturn(group);
        when(rolePrivilegesRepository.save(any(RolePrivileges.class))).thenReturn(rolePrivilege);

        RolePrivileges relation = rolePrivilegesService.relation(1L, 1L, "");
        assertEquals(1, relation.getRoleId().getId());
        verify(rolePrivilegesRepository).save(any(RolePrivileges.class));
        verify(groupRepository).save(any(Group.class));
    }

    @Test
    void removeRelation() {
        when(rolePrivilegesRepository.findByRoleIdAndPrivilegeId(anyLong(), anyLong())).thenReturn(Optional.of(rolePrivilege));
        when(privilegeRepository.findById(anyLong())).thenReturn(Optional.of(privilege));
        when(groupRepository.findAllByRoleId(anyLong())).thenReturn(List.of(group));
        when(groupRepository.save(any(Group.class))).thenReturn(group);

        rolePrivilegesService.removeRelation(1L, 2L, "test");
        verify(groupRepository).save(any(Group.class));
    }

    @Test
    void removeRelation_empty_action() {
        ReflectionTestUtils.setField(rolePrivilege, "id", 1L);
        when(rolePrivilegesRepository.findByRoleIdAndPrivilegeId(anyLong(), anyLong())).thenReturn(Optional.of(rolePrivilege));
        when(privilegeRepository.findById(anyLong())).thenReturn(Optional.of(privilege));
        when(groupRepository.findAllByRoleId(anyLong())).thenReturn(List.of(group));
        when(groupRepository.save(any(Group.class))).thenReturn(group);

        rolePrivilegesService.removeRelation(1L, 2L, "");
        verify(rolePrivilegesRepository).deleteById(anyLong());
        verify(groupRepository).save(any(Group.class));
    }
}
