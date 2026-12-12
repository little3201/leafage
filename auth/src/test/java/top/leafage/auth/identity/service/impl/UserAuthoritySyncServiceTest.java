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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.test.util.ReflectionTestUtils;
import top.leafage.auth.identity.domain.Group;
import top.leafage.auth.identity.domain.GroupAuthority;
import top.leafage.auth.identity.domain.GroupPrivilege;
import top.leafage.auth.identity.domain.GroupRole;
import top.leafage.auth.identity.domain.Privilege;
import top.leafage.auth.identity.domain.RolePrivilege;
import top.leafage.auth.identity.domain.User;
import top.leafage.auth.identity.domain.UserRole;
import top.leafage.auth.identity.repository.GroupRepository;
import top.leafage.auth.identity.repository.PrivilegeRepository;
import top.leafage.auth.identity.repository.RolePrivilegeRepository;
import top.leafage.auth.identity.repository.UserRepository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

/**
 * user authority sync service test.
 *
 * @author wq li
 **/
@ExtendWith(MockitoExtension.class)
class UserAuthoritySyncServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private GroupRepository groupRepository;

    @Mock
    private RolePrivilegeRepository rolePrivilegeRepository;

    @Mock
    private PrivilegeRepository privilegeRepository;

    @Mock
    private JdbcTemplate jdbcTemplate;

    @InjectMocks
    private UserAuthoritySyncService authoritySyncService;

    private Privilege privilege;

    @BeforeEach
    void setUp() {
        privilege = new Privilege();
        privilege.setName("users");
        ReflectionTestUtils.setField(privilege, "id", 10L);
    }

    @Test
    void refreshUser() {
        User user = new User("test", "password", "Test", "test@example.com");
        user.setRoles(Set.of(new UserRole(2L)));
        RolePrivilege rolePrivilege = new RolePrivilege(10L, Set.of("view"));
        when(rolePrivilegeRepository.findAllByRoleId(2L)).thenReturn(List.of(rolePrivilege));
        when(privilegeRepository.findById(10L)).thenReturn(Optional.of(privilege));

        authoritySyncService.refreshUser(user);

        verify(userRepository).save(user);
        verify(jdbcTemplate).update("DELETE FROM authorities WHERE username = ?", "test");
        verify(jdbcTemplate).update("INSERT INTO authorities (username, authority) VALUES (?, ?)", "test", "users");
        verify(jdbcTemplate).update("INSERT INTO authorities (username, authority) VALUES (?, ?)", "test", "users:view");
    }

    @Test
    void refreshUser_no_roles() {
        User user = new User("test", "password", "Test", "test@example.com");

        authoritySyncService.refreshUser(user);

        verify(userRepository).save(user);
        verify(jdbcTemplate).update("DELETE FROM authorities WHERE username = ?", "test");
        verifyNoMoreInteractions(jdbcTemplate);
    }

    @Test
    void refreshGroup() {
        Group group = new Group("group", null);
        ReflectionTestUtils.setField(group, "id", 1L);
        group.setGroupPrivileges(Set.of(new GroupPrivilege(10L, Set.of("view"))));
        group.setRoles(Set.of(new GroupRole(AggregateReference.to(2L))));
        when(privilegeRepository.findById(10L)).thenReturn(Optional.of(privilege));
        when(rolePrivilegeRepository.findAllByRoleId(2L))
                .thenReturn(List.of(new RolePrivilege(10L, Set.of("edit"))));

        authoritySyncService.refreshGroup(group);

        Set<String> authorities = group.getAuthorities().stream()
                .map(GroupAuthority::getAuthority)
                .collect(Collectors.toSet());
        assertEquals(Set.of("users", "users:view", "users:edit"), authorities);
        verify(groupRepository).save(group);
    }

    @Test
    void refreshByRole() {
        when(userRepository.findAllByRoleId(1L)).thenReturn(Collections.emptyList());
        when(groupRepository.findAllByRoleId(1L)).thenReturn(Collections.emptyList());

        authoritySyncService.refreshByRole(1L);

        verify(userRepository).findAllByRoleId(1L);
        verify(groupRepository).findAllByRoleId(1L);
    }

    @Test
    void refreshAll() {
        when(userRepository.findAll()).thenReturn(Collections.emptyList());
        when(groupRepository.findAll()).thenReturn(Collections.emptyList());

        authoritySyncService.refreshAll();

        verify(userRepository).findAll();
        verify(groupRepository).findAll();
    }
}
