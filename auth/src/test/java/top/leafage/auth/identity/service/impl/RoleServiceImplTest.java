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
import top.leafage.auth.identity.domain.Role;
import top.leafage.auth.identity.domain.dto.RoleDTO;
import top.leafage.auth.identity.domain.vo.RoleVO;
import top.leafage.auth.identity.repository.GroupRepository;
import top.leafage.auth.identity.repository.RolePrivilegesRepository;
import top.leafage.auth.identity.repository.RoleRepository;
import top.leafage.auth.identity.repository.UserRepository;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.when;
import static org.mockito.Mockito.*;

/**
 * role service test
 *
 * @author wq li
 **/
@ExtendWith(MockitoExtension.class)
class RoleServiceImplTest {

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private GroupRepository groupRepository;

    @Mock
    private RolePrivilegesRepository rolePrivilegesRepository;

    @Mock
    private UserAuthoritySyncService authoritySyncService;

    @Mock
    private JdbcAggregateTemplate jdbcAggregateTemplate;

    @InjectMocks
    private RoleServiceImpl roleService;

    private RoleDTO dto;
    private Role entity;

    @BeforeEach
    void setUp() {
        dto = new RoleDTO();
        dto.setName("test");

        entity = RoleDTO.toEntity(dto);
    }

    @Test
    void retrieve() {
        when(jdbcAggregateTemplate.findAll(any(Query.class), eq(Role.class)))
                .thenReturn(List.of(entity));

        when(jdbcAggregateTemplate.count(any(Query.class), eq(Role.class)))
                .thenReturn(1L);

        Page<RoleVO> voPage = roleService.retrieve(0, 2, "id", true, "test");
        assertEquals(1, voPage.getTotalElements());
        assertEquals(1, voPage.getContent().size());
    }

    @Test
    void fetch() {
        when(roleRepository.findById(anyLong())).thenReturn(Optional.of(entity));

        RoleVO vo = roleService.fetch(anyLong());
        assertNotNull(vo);
        assertEquals("test", vo.name());
        verify(roleRepository).findById(anyLong());
    }

    @Test
    void fetch_not_found() {
        when(roleRepository.findById(anyLong())).thenReturn(Optional.empty());

        NoSuchElementException exception = assertThrows(
                NoSuchElementException.class,
                () -> roleService.fetch(anyLong())
        );
        assertEquals("role not found: 0", exception.getMessage());
        verify(roleRepository).findById(anyLong());
    }

    @Test
    void create() {
        when(roleRepository.existsByName("test")).thenReturn(false);
        when(roleRepository.save(any(Role.class))).thenReturn(entity);

        RoleVO vo = roleService.create(dto);
        assertNotNull(vo);
        assertEquals("test", vo.name());
        verify(roleRepository).save(any(Role.class));
    }

    @Test
    void create_username_conflict() {
        when(roleRepository.existsByName("test")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> roleService.create(dto)
        );
        assertEquals("name already exists: test", exception.getMessage());
        verify(roleRepository, never()).save(any());
    }

    @Test
    void modify() {
        when(roleRepository.findById(anyLong())).thenReturn(Optional.of(entity));
        when(roleRepository.existsByName("demo")).thenReturn(false);
        when(roleRepository.save(any(Role.class))).thenReturn(entity);

        dto.setName("demo");
        RoleVO vo = roleService.modify(1L, dto);
        assertNotNull(vo);
        assertEquals("demo", vo.name());
        verify(roleRepository).save(any(Role.class));
    }

    @Test
    void modify_username_conflict() {
        when(roleRepository.findById(anyLong())).thenReturn(Optional.of(entity));
        when(roleRepository.existsByName("demo")).thenReturn(true);

        dto.setName("demo");
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> roleService.modify(1L, dto)
        );
        assertEquals("name already exists: demo", exception.getMessage());
    }

    @Test
    void remove() {
        when(roleRepository.existsById(anyLong())).thenReturn(true);

        roleService.remove(anyLong());
        verify(roleRepository).deleteById(anyLong());
    }

    @Test
    void remove_not_found() {
        when(roleRepository.existsById(anyLong())).thenReturn(false);

        NoSuchElementException exception = assertThrows(
                NoSuchElementException.class,
                () -> roleService.remove(anyLong())
        );
        assertEquals("role not found: 0", exception.getMessage());
    }

    @Test
    void enable() {
        when(roleRepository.existsById(anyLong())).thenReturn(true);
        when(roleRepository.updateEnabledById(anyLong())).thenReturn(1);

        boolean enabled = roleService.enable(1L);
        assertTrue(enabled);
    }

    @Test
    void enable_not_found() {
        when(roleRepository.existsById(anyLong())).thenReturn(false);

        NoSuchElementException exception = assertThrows(
                NoSuchElementException.class,
                () -> roleService.enable(1L)
        );
        assertEquals("role not found: 1", exception.getMessage());
    }
}