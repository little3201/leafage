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
import top.leafage.auth.identity.domain.GroupPrivilegeActions;
import top.leafage.auth.identity.domain.GroupPrivileges;
import top.leafage.auth.identity.domain.Privilege;
import top.leafage.auth.identity.domain.PrivilegeActions;
import top.leafage.auth.identity.repository.GroupPrivilegesRepository;
import top.leafage.auth.identity.repository.GroupRepository;
import top.leafage.auth.identity.repository.PrivilegeRepository;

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
 * group privileges service test
 *
 * @author wq li
 **/
@ExtendWith(MockitoExtension.class)
class GroupPrivilegesServiceImplTest {

    @Mock
    private GroupRepository groupRepository;

    @Mock
    private GroupPrivilegesRepository groupPrivilegesRepository;

    @Mock
    private PrivilegeRepository privilegeRepository;

    @InjectMocks
    private GroupPrivilegesServiceImpl groupPrivilegesService;

    private Privilege privilege;
    private Group group;
    private GroupPrivileges groupPrivileges;

    @BeforeEach
    void setUp() {
        privilege = new Privilege();
        privilege.setName("test");
        privilege.setActions(Set.of(new PrivilegeActions("create")));

        group = new Group("test", null);
        group.setAuthorities(new HashSet<>(Set.of(new GroupAuthorities("test"))));

        groupPrivileges = new GroupPrivileges(1L, 1L, Set.of(new GroupPrivilegeActions("test")));
    }

    @Test
    void privileges() {
        when(groupPrivilegesRepository.findAllByGroupId(anyLong())).thenReturn(List.of(mock(GroupPrivileges.class)));

        List<GroupPrivileges> members = groupPrivilegesService.privileges(1L);
        assertEquals(1, members.size());
        verify(groupPrivilegesRepository).findAllByGroupId(anyLong());
    }

    @Test
    void groups() {
        when(groupPrivilegesRepository.findAllByPrivilegeId(anyLong())).thenReturn(List.of(mock(GroupPrivileges.class)));

        List<GroupPrivileges> groups = groupPrivilegesService.groups(1L);
        assertEquals(1, groups.size());
        verify(groupPrivilegesRepository).findAllByPrivilegeId(anyLong());
    }

    @Test
    void relation() {
        when(privilegeRepository.findById(anyLong())).thenReturn(Optional.of(privilege));
        when(groupRepository.findById(anyLong())).thenReturn(Optional.of(group));
        when(groupRepository.save(any(Group.class))).thenReturn(group);
        when(groupPrivilegesRepository.save(any(GroupPrivileges.class))).thenReturn(groupPrivileges);

        GroupPrivileges relation = groupPrivilegesService.relation(1L, 2L, "test");
        assertEquals(1, relation.getGroupId().getId());
        verify(groupPrivilegesRepository).save(any());
        verify(groupRepository).save(any(Group.class));
    }

    @Test
    void removeRelation() {
        when(groupPrivilegesRepository.findByGroupIdAndPrivilegeId(anyLong(), anyLong())).thenReturn(Optional.of(groupPrivileges));
        when(privilegeRepository.findById(anyLong())).thenReturn(Optional.of(privilege));
        when(groupRepository.findById(anyLong())).thenReturn(Optional.of(group));
        when(groupRepository.save(any(Group.class))).thenReturn(group);

        groupPrivilegesService.removeRelation(1L, 2L, "test");
        verify(groupRepository).save(any(Group.class));
    }

    @Test
    void removeRelation_empty_action() {
        ReflectionTestUtils.setField(groupPrivileges, "id", 1L);
        when(groupPrivilegesRepository.findByGroupIdAndPrivilegeId(anyLong(), anyLong())).thenReturn(Optional.of(groupPrivileges));
        when(privilegeRepository.findById(anyLong())).thenReturn(Optional.of(privilege));
        when(groupRepository.findById(anyLong())).thenReturn(Optional.of(group));
        when(groupRepository.save(any(Group.class))).thenReturn(group);

        groupPrivilegesService.removeRelation(1L, 2L, "");
        verify(groupPrivilegesRepository).deleteById(anyLong());
        verify(groupRepository).save(any(Group.class));
    }
}
