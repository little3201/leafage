/*
 * Copyright(c) 2019-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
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
import top.leafage.auth.identity.domain.Role;
import top.leafage.auth.identity.domain.User;
import top.leafage.auth.identity.domain.UserRole;
import top.leafage.auth.identity.domain.dto.UserDTO;
import top.leafage.auth.identity.domain.vo.RoleVO;
import top.leafage.auth.identity.domain.vo.UserVO;
import top.leafage.auth.identity.repository.RoleRepository;
import top.leafage.auth.identity.repository.UserRepository;

import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.BDDMockito.when;
import static org.mockito.Mockito.*;

/**
 * user service test
 *
 * @author wq li
 **/
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private AuthoritySyncService authoritySyncService;

    @Mock
    private JdbcAggregateTemplate jdbcAggregateTemplate;

    @InjectMocks
    private UserServiceImpl userService;

    private UserDTO dto;
    private User entity;

    @BeforeEach
    void setUp() {
        dto = new UserDTO();
        dto.setUsername("test");
        dto.setFullName("test");
        dto.setEmail("test@example.com");

        entity = UserDTO.toEntity(dto, "123");
    }

    @Test
    void retrieve() {
        when(jdbcAggregateTemplate.findAll(any(Query.class), eq(User.class)))
                .thenReturn(List.of(entity));

        when(jdbcAggregateTemplate.count(any(Query.class), eq(User.class)))
                .thenReturn(1L);

        Page<UserVO> voPage = userService.retrieve(0, 2, "id", true, "username:like:test");
        assertEquals(1, voPage.getTotalElements());
        assertEquals(1, voPage.getContent().size());
    }

    @Test
    void fetch() {
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(entity));

        UserVO vo = userService.fetch(anyLong());
        assertNotNull(vo);
        assertEquals("test", vo.username());
        verify(userRepository).findById(anyLong());
    }

    @Test
    void fetch_not_found() {
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());

        NoSuchElementException exception = assertThrows(
                NoSuchElementException.class,
                () -> userService.fetch(anyLong())
        );
        assertEquals("user not found: 0", exception.getMessage());
        verify(userRepository).findById(anyLong());
    }

    @Test
    void create() {
        when(userRepository.existsByUsername("test")).thenReturn(false);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(entity);

        UserVO vo = userService.create(dto);
        assertNotNull(vo);
        assertEquals("test", vo.username());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void create_username_conflict() {
        when(userRepository.existsByUsername("test")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.create(dto)
        );
        assertEquals("username already exists: test", exception.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void modify() {
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(entity));
        when(userRepository.existsByUsername("demo")).thenReturn(false);
        when(userRepository.existsByEmail("demo@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(entity);

        dto.setUsername("demo");
        dto.setEmail("demo@example.com");
        UserVO vo = userService.modify(1L, dto);
        assertNotNull(vo);
        assertEquals("demo", vo.username());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void modify_username_conflict() {
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(entity));
        when(userRepository.existsByUsername("demo")).thenReturn(true);

        dto.setUsername("demo");
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.modify(1L, dto)
        );
        assertEquals("username already exists: demo", exception.getMessage());
    }

    @Test
    void roles() {
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(entity));

        var roles = userService.roles(1L);
        assertNotNull(roles);
        verify(userRepository).findById(anyLong());
    }

    @Test
    void addRoles() {
        Role role = new Role("role", "ROLE");
        ReflectionTestUtils.setField(role, "id", 2L);
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(entity));
        when(roleRepository.findAllById(anySet())).thenReturn(List.of(role));

        userService.addRoles(1L, Set.of(2L));

        verify(authoritySyncService).refreshUser(entity);
    }

    @Test
    void remove() {
        when(userRepository.existsById(anyLong())).thenReturn(true);
        userService.remove(anyLong());

        verify(userRepository).deleteById(anyLong());
    }

    @Test
    void remove_not_found() {
        when(userRepository.existsById(anyLong())).thenReturn(false);

        NoSuchElementException exception = assertThrows(
                NoSuchElementException.class,
                () -> userService.remove(anyLong())
        );
        assertEquals("user not found: 0", exception.getMessage());
    }

    @Test
    void enable() {
        when(userRepository.existsById(anyLong())).thenReturn(true);
        when(userRepository.updateEnabledById(anyLong(), anyBoolean())).thenReturn(1);

        boolean enabled = userService.enable(1L);
        assertTrue(enabled);
    }

    @Test
    void enable_not_found() {
        when(userRepository.existsById(anyLong())).thenReturn(false);

        NoSuchElementException exception = assertThrows(
                NoSuchElementException.class,
                () -> userService.enable(1L)
        );
        assertEquals("user not found: 1", exception.getMessage());
    }


    @Test
    void roles_with_data() {
        entity.setRoles(new HashSet<>(Set.of(new UserRole(2L))));
        when(userRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(roleRepository.findAllById(Set.of(2L))).thenReturn(List.of(role(2L)));

        List<RoleVO> roles = userService.roles(1L);

        assertEquals(1, roles.size());
        assertEquals(2L, roles.getFirst().id());
    }

    @Test
    void removeRoles() {
        entity.setRoles(new HashSet<>(Set.of(new UserRole(2L))));
        when(userRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(roleRepository.findAllById(Set.of(2L))).thenReturn(List.of(role(2L)));

        userService.removeRoles(1L, Set.of(2L));

        assertTrue(entity.getRoles().isEmpty());
        verify(authoritySyncService).refreshUser(entity);
    }

    @Test
    void addRoles_existing() {
        entity.setRoles(new HashSet<>(Set.of(new UserRole(2L))));
        when(userRepository.findById(1L)).thenReturn(Optional.of(entity));

        userService.addRoles(1L, Set.of(2L));

        verify(roleRepository, never()).findAllById(any());
        verify(authoritySyncService, never()).refreshUser(any(User.class));
    }

    private Role role(Long id) {
        Role role = new Role("role", "ROLE");
        ReflectionTestUtils.setField(role, "id", id);
        return role;
    }
}
