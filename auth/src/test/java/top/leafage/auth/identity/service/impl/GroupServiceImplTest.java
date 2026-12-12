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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;
import org.springframework.data.relational.core.query.Query;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.data.jdbc.core.mapping.AggregateReference;
import top.leafage.auth.identity.domain.Group;
import top.leafage.auth.identity.domain.GroupMember;
import top.leafage.auth.identity.domain.GroupPrivilege;
import top.leafage.auth.identity.domain.GroupRole;
import top.leafage.auth.identity.domain.Privilege;
import top.leafage.auth.identity.domain.PrivilegeAction;
import top.leafage.auth.identity.domain.Role;
import top.leafage.auth.identity.domain.User;
import top.leafage.auth.identity.domain.dto.GroupDTO;
import top.leafage.auth.identity.domain.dto.PrivilegeActionsDTO;
import top.leafage.auth.identity.domain.vo.GroupVO;
import top.leafage.auth.identity.domain.vo.PrivilegeActionsVO;
import top.leafage.auth.identity.domain.vo.RoleVO;
import top.leafage.auth.identity.domain.vo.UserVO;
import top.leafage.auth.identity.repository.GroupRepository;
import top.leafage.auth.identity.repository.PrivilegeRepository;
import top.leafage.auth.identity.repository.RoleRepository;
import top.leafage.auth.identity.repository.UserRepository;
import top.leafage.common.data.core.domain.TreeNode;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.BDDMockito.when;
import static org.mockito.Mockito.*;


/**
 * group service test
 *
 * @author wq li
 **/
@ExtendWith(MockitoExtension.class)
class GroupServiceImplTest {

    @Mock
    private GroupRepository groupRepository;

    @Mock
    private PrivilegeRepository privilegeRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserAuthoritySyncService authoritySyncService;

    @Mock
    private JdbcAggregateTemplate jdbcAggregateTemplate;

    @InjectMocks
    private GroupServiceImpl groupService;

    private GroupDTO dto;
    private Group entity;

    @BeforeEach
    void setUp() {
        dto = new GroupDTO();
        dto.setName("test");
        dto.setSuperiorId(1L);

        entity = new Group("test", null);
    }

    @Test
    void retrieve() {
        when(jdbcAggregateTemplate.findAll(any(Query.class), eq(Group.class)))
                .thenReturn(List.of(entity));

        when(jdbcAggregateTemplate.count(any(Query.class), eq(Group.class)))
                .thenReturn(1L);

        Page<GroupVO> voPage = groupService.retrieve(0, 2, "id", true, "name:like:test");
        assertEquals(1, voPage.getTotalElements());
        assertEquals(1, voPage.getContent().size());
    }

    @Test
    void tree() {
        ReflectionTestUtils.setField(entity, "id", 1L);
        Group child = new Group("child", AggregateReference.to(1L));
        ReflectionTestUtils.setField(child, "id", 2L);

        when(groupRepository.findAll()).thenReturn(List.of(entity, child));

        List<TreeNode<Long>> nodes = groupService.tree();
        assertEquals(1, nodes.size());
        assertEquals(1, nodes.getFirst().getChildren().size());
        verify(groupRepository).findAll();
    }

    @Test
    void tree_null() {
        when(groupRepository.findAll()).thenReturn(Collections.emptyList());

        List<TreeNode<Long>> nodes = groupService.tree();
        assertEquals(0, nodes.size());
        verify(groupRepository).findAll();
    }

    @Test
    void fetch() {
        when(groupRepository.findById(anyLong())).thenReturn(Optional.of(entity));

        GroupVO vo = groupService.fetch(anyLong());
        assertNotNull(vo);
        assertEquals("test", vo.name());
        verify(groupRepository).findById(anyLong());
    }

    @Test
    void fetch_not_found() {
        when(groupRepository.findById(anyLong())).thenReturn(Optional.empty());

        NoSuchElementException exception = assertThrows(
                NoSuchElementException.class,
                () -> groupService.fetch(anyLong())
        );
        assertEquals("group not found: 0", exception.getMessage());
        verify(groupRepository).findById(anyLong());
    }

    @Test
    void create() {
        when(groupRepository.existsByName("test")).thenReturn(false);
        when(groupRepository.save(any(Group.class))).thenReturn(entity);

        GroupVO vo = groupService.create(dto);
        assertNotNull(vo);
        assertEquals("test", vo.name());
        verify(groupRepository).save(any(Group.class));
    }

    @Test
    void create_name_conflict() {
        when(groupRepository.existsByName("test")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> groupService.create(dto)
        );
        assertEquals("name already exists: test", exception.getMessage());
        verify(groupRepository, never()).save(any());
    }

    @Test
    void modify() {
        when(groupRepository.findById(anyLong())).thenReturn(Optional.of(entity));
        when(groupRepository.existsByName("demo")).thenReturn(false);
        when(groupRepository.save(any(Group.class))).thenReturn(entity);

        dto.setName("demo");
        GroupVO vo = groupService.modify(1L, dto);
        assertNotNull(vo);
        assertEquals("demo", vo.name());
        verify(groupRepository).save(any(Group.class));
    }

    @Test
    void modify_username_conflict() {
        when(groupRepository.findById(anyLong())).thenReturn(Optional.of(entity));
        when(groupRepository.existsByName("demo")).thenReturn(true);

        dto.setName("demo");
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> groupService.modify(1L, dto)
        );
        assertEquals("name already exists: demo", exception.getMessage());
    }

    @Test
    void remove() {
        when(groupRepository.existsById(anyLong())).thenReturn(true);
        groupService.remove(1L);

        verify(groupRepository).deleteById(anyLong());
    }

    @Test
    void remove_not_found() {
        when(groupRepository.existsById(anyLong())).thenReturn(false);

        NoSuchElementException exception = assertThrows(
                NoSuchElementException.class,
                () -> groupService.remove(anyLong())
        );
        assertEquals("group not found: 0", exception.getMessage());
    }

    @Test
    void enable() {
        when(groupRepository.existsById(anyLong())).thenReturn(true);
        when(groupRepository.enableById(anyLong())).thenReturn(1);

        boolean enabled = groupService.enable(1L);
        assertTrue(enabled);
    }

    @Test
    void enable_not_found() {
        when(groupRepository.existsById(anyLong())).thenReturn(false);

        NoSuchElementException exception = assertThrows(
                NoSuchElementException.class,
                () -> groupService.enable(1L)
        );
        assertEquals("group not found: 1", exception.getMessage());
    }

    @Test
    void disable() {
        when(groupRepository.existsById(anyLong())).thenReturn(true);
        when(groupRepository.disableById(anyLong())).thenReturn(1);

        assertTrue(groupService.disable(1L));
    }

    @Test
    void disable_not_found() {
        when(groupRepository.existsById(anyLong())).thenReturn(false);

        assertThrows(NoSuchElementException.class, () -> groupService.disable(1L));
    }

    @Test
    void addMembers() {
        Group group = groupWithId();
        group.setMembers(new HashSet<>());
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(userRepository.findAllByUsernameIn(Set.of("test"))).thenReturn(List.of(user("test")));
        when(groupRepository.save(group)).thenReturn(group);

        groupService.addMembers(1L, Set.of("test"));

        assertTrue(group.getMembers().stream().anyMatch(member -> "test".equals(member.getUsername())));
        verify(groupRepository).save(group);
    }

    @Test
    void addMembers_existing() {
        Group group = groupWithId();
        group.setMembers(new HashSet<>(Set.of(new GroupMember("test"))));
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));

        groupService.addMembers(1L, Set.of("test"));

        verify(userRepository, never()).findAllByUsernameIn(anySet());
        verify(groupRepository, never()).save(any());
    }

    @Test
    void members() {
        Group group = groupWithId();
        group.setMembers(Set.of(new GroupMember("test")));
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(userRepository.findAllByUsernameIn(Set.of("test"))).thenReturn(List.of(user("test")));

        List<UserVO> members = groupService.members(1L);

        assertEquals(1, members.size());
        assertEquals("test", members.getFirst().username());
    }

    @Test
    void removeMembers() {
        Group group = groupWithId();
        group.setMembers(new HashSet<>(Set.of(new GroupMember("test"))));
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(groupRepository.save(group)).thenReturn(group);

        groupService.removeMembers(1L, Set.of("test"));

        assertTrue(group.getMembers().isEmpty());
        verify(groupRepository).save(group);
    }

    @Test
    void addRoles() {
        Group group = groupWithId();
        group.setRoles(new HashSet<>());
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(roleRepository.findAllById(Set.of(2L))).thenReturn(List.of(role(2L)));

        groupService.addRoles(1L, Set.of(2L));

        assertTrue(group.getRoles().stream()
                .anyMatch(item -> Long.valueOf(2L).equals(item.getRoleId().getId())));
        verify(authoritySyncService).refreshGroup(group);
    }

    @Test
    void roles() {
        Group group = groupWithId();
        group.setRoles(Set.of(new GroupRole(AggregateReference.to(2L))));
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(roleRepository.findAllById(Set.of(2L))).thenReturn(List.of(role(2L)));

        List<RoleVO> roles = groupService.roles(1L);

        assertEquals(1, roles.size());
        assertEquals(2L, roles.getFirst().id());
    }

    @Test
    void removeRoles() {
        Group group = groupWithId();
        group.setRoles(new HashSet<>(Set.of(new GroupRole(AggregateReference.to(2L)))));
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));

        groupService.removeRoles(1L, Set.of(2L));

        assertTrue(group.getRoles().isEmpty());
        verify(authoritySyncService).refreshGroup(group);
    }

    @Test
    void authorize() {
        Group group = groupWithId();
        group.setGroupPrivileges(new HashSet<>());
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(privilegeRepository.findAllById(Set.of(10L)))
                .thenReturn(List.of(privilege(10L, "users", "view")));

        groupService.authorize(1L, List.of(privilegeActions(10L, "view")));

        assertEquals(1, group.getGroupPrivileges().size());
        verify(authoritySyncService).refreshGroup(group);
    }

    @Test
    void authorize_invalid_action() {
        Group group = groupWithId();
        group.setGroupPrivileges(new HashSet<>());
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(privilegeRepository.findAllById(Set.of(10L)))
                .thenReturn(List.of(privilege(10L, "users", "view")));

        assertThrows(IllegalArgumentException.class,
                () -> groupService.authorize(1L, List.of(privilegeActions(10L, "delete"))));
    }

    @Test
    void privileges() {
        Group group = groupWithId();
        GroupPrivilege groupPrivilege = new GroupPrivilege(10L, Set.of("view"));
        ReflectionTestUtils.setField(groupPrivilege, "id", 1L);
        group.setGroupPrivileges(Set.of(groupPrivilege));
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));

        List<PrivilegeActionsVO> privileges = groupService.privileges(1L);

        assertEquals(1, privileges.size());
        assertEquals(10L, privileges.getFirst().privilegeId());
        assertEquals(Set.of("view"), privileges.getFirst().actions());
    }

    @Test
    void removePrivilege_action() {
        Group group = groupWithId();
        GroupPrivilege groupPrivilege = new GroupPrivilege(10L, Set.of("view"));
        group.setGroupPrivileges(new HashSet<>(Set.of(groupPrivilege)));
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));
        when(privilegeRepository.findById(10L))
                .thenReturn(Optional.of(privilege(10L, "users", "view")));

        groupService.removePrivilege(1L, 10L, "view");

        assertTrue(groupPrivilege.getActions().isEmpty());
        verify(authoritySyncService).refreshGroup(group);
    }

    @Test
    void removePrivilege() {
        Group group = groupWithId();
        group.setGroupPrivileges(new HashSet<>(Set.of(new GroupPrivilege(10L, Set.of("view")))));
        when(groupRepository.findById(1L)).thenReturn(Optional.of(group));

        groupService.removePrivilege(1L, 10L, null);

        assertTrue(group.getGroupPrivileges().isEmpty());
        verify(authoritySyncService).refreshGroup(group);
    }

    private Group groupWithId() {
        ReflectionTestUtils.setField(entity, "id", 1L);
        return entity;
    }

    private Role role(Long id) {
        Role role = new Role("role", "ROLE");
        ReflectionTestUtils.setField(role, "id", id);
        return role;
    }

    private User user(String username) {
        return new User(username, "password", "Test", "test@example.com");
    }

    private Privilege privilege(Long id, String name, String... actions) {
        Privilege privilege = new Privilege();
        ReflectionTestUtils.setField(privilege, "id", id);
        privilege.setName(name);
        privilege.setActions(Arrays.stream(actions).map(PrivilegeAction::new).collect(Collectors.toSet()));
        return privilege;
    }

    private PrivilegeActionsDTO privilegeActions(Long privilegeId, String... actions) {
        PrivilegeActionsDTO dto = new PrivilegeActionsDTO();
        dto.setPrivilegeId(privilegeId);
        dto.setActions(Set.of(actions));
        return dto;
    }
}