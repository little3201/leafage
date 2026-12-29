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
 */
package top.leafage.auth.identity.service.impl;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import top.leafage.auth.identity.domain.Role;
import top.leafage.auth.identity.domain.User;
import top.leafage.auth.identity.domain.dto.UserDTO;
import top.leafage.auth.identity.domain.vo.RoleVO;
import top.leafage.auth.identity.domain.vo.UserVO;
import top.leafage.auth.identity.repository.RoleRepository;
import top.leafage.auth.identity.repository.UserRepository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.when;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/**
 * User service test
 *
 * @author wq li
 **/
@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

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
        Page<User> page = new PageImpl<>(List.of(entity));

        when(userRepository.findAll(ArgumentMatchers.<Specification<User>>any(),
                any(Pageable.class))).thenReturn(page);

        Page<UserVO> voPage = userService.retrieve(0, 2, "id", true, "username:like:test");
        assertEquals(1, voPage.getTotalElements());
        assertEquals(1, voPage.getContent().size());
        verify(userRepository).findAll(ArgumentMatchers.<Specification<User>>any(), any(Pageable.class));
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
    void fetch_current_user() {
        when(userRepository.findCurrentUser()).thenReturn(Optional.of(entity));

        UserVO vo = userService.fetch();
        assertNotNull(vo);
        assertEquals("test", vo.username());
        verify(userRepository).findCurrentUser();
    }

    @Test
    void fetch_current_user_not_found() {
        when(userRepository.findCurrentUser()).thenReturn(Optional.empty());

        UserVO vo = userService.fetch();
        assertNull(vo);
        verify(userRepository).findCurrentUser();
    }

    @Test
    void fetch_not_found() {
        when(userRepository.findById(anyLong())).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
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
    void remove() {
        when(userRepository.existsById(anyLong())).thenReturn(true);
        userService.remove(anyLong());

        verify(userRepository).deleteById(anyLong());
    }

    @Test
    void remove_not_found() {
        when(userRepository.existsById(anyLong())).thenReturn(false);

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> userService.remove(anyLong())
        );
        assertEquals("user not found: 0", exception.getMessage());
    }

    @Test
    void enable() {
        when(userRepository.existsById(anyLong())).thenReturn(true);
        when(userRepository.updateEnabledById(anyLong(), eq(true))).thenReturn(1);

        boolean enabled = userService.enable(1L);
        assertTrue(enabled);
    }

    @Test
    void enable_not_found() {
        when(userRepository.existsById(anyLong())).thenReturn(false);

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> userService.enable(1L)
        );
        assertEquals("user not found: 1", exception.getMessage());
    }

    @Test
    void disable() {
        when(userRepository.existsById(anyLong())).thenReturn(true);
        when(userRepository.updateEnabledById(anyLong(), eq(false))).thenReturn(1);

        boolean disabled = userService.disable(1L);
        assertTrue(disabled);
    }

    @Test
    void disable_not_found() {
        when(userRepository.existsById(anyLong())).thenReturn(false);

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> userService.disable(1L)
        );
        assertEquals("user not found: 1", exception.getMessage());
    }

    @Test
    void roles() {
        Role role = new Role("admin", "ADMIN");
        entity.addRole(role);
        when(userRepository.findWithRolesById(anyLong())).thenReturn(Optional.of(entity));

        List<RoleVO> roles = userService.roles(1L);

        assertEquals(1, roles.size());
        assertEquals("admin", roles.getFirst().name());
        verify(userRepository).findWithRolesById(anyLong());
    }

    @Test
    void roles_not_found() {
        when(userRepository.findWithRolesById(anyLong())).thenReturn(Optional.empty());

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> userService.roles(1L)
        );
        assertEquals("user not found: 1", exception.getMessage());
    }

    @Test
    void addRoles() {
        Role role = new Role("admin", "ADMIN");
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(entity));
        when(roleRepository.findAllById(Set.of(1L))).thenReturn(List.of(role));

        userService.addRoles(1L, Set.of(1L));

        assertTrue(entity.getRoles().contains(role));
        verify(roleRepository).findAllById(Set.of(1L));
    }

    @Test
    void removeRoles() {
        Role role = new Role("admin", "ADMIN");
        entity.addRole(role);
        when(userRepository.findById(anyLong())).thenReturn(Optional.of(entity));
        when(roleRepository.findAllById(Set.of(1L))).thenReturn(List.of(role));

        userService.removeRoles(1L, Set.of(1L));

        assertFalse(entity.getRoles().contains(role));
        verify(roleRepository).findAllById(Set.of(1L));
    }
}
