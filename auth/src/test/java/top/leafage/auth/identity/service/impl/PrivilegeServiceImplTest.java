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
import top.leafage.auth.identity.domain.Privilege;
import top.leafage.auth.identity.domain.dto.PrivilegeDTO;
import top.leafage.auth.identity.domain.vo.PrivilegeVO;
import top.leafage.auth.identity.repository.PrivilegeRepository;
import top.leafage.auth.identity.service.AuthoritySyncService;
import top.leafage.common.data.core.domain.TreeNode;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.when;
import static org.mockito.Mockito.verify;


/**
 * Pivilege service test
 *
 * @author wq li
 **/
@ExtendWith(MockitoExtension.class)
class PrivilegeServiceImplTest {

    @Mock
    private PrivilegeRepository privilegeRepository;

    @Mock
    private AuthoritySyncService authoritySyncService;

    @InjectMocks
    private PrivilegeServiceImpl privilegeService;

    private PrivilegeDTO dto;
    private Privilege entity;

    @BeforeEach
    void init() {
        dto = new PrivilegeDTO();
        dto.setName("test");
        dto.setPath("/test");
        dto.setComponent("#");
        dto.setSuperiorId(1L);

        entity = PrivilegeDTO.toEntity(dto);
    }

    @Test
    void retrieve() {
        Page<Privilege> page = new PageImpl<>(List.of(entity));

        when(privilegeRepository.findAll(ArgumentMatchers.<Specification<Privilege>>any(),
                any(Pageable.class))).thenReturn(page);

        Page<PrivilegeVO> voPage = privilegeService.retrieve(0, 2, "id", true, null);
        assertEquals(1, voPage.getTotalElements());
        assertEquals(1, voPage.getContent().size());
        verify(privilegeRepository).findAll(ArgumentMatchers.<Specification<Privilege>>any(), any(Pageable.class));
    }

    @Test
    void fetch() {
        when(privilegeRepository.findById(anyLong())).thenReturn(Optional.of(entity));

        PrivilegeVO vo = privilegeService.fetch(1L);
        assertNotNull(vo);
        assertEquals("test", vo.name());
        verify(privilegeRepository).findById(anyLong());
    }

    @Test
    void subset() {
        when(privilegeRepository.findAllBySuperiorId(anyLong())).thenReturn(List.of(entity));

        List<PrivilegeVO> voList = privilegeService.subset(1L);
        assertEquals(1, voList.size());
    }

    @Test
    void subset_empty() {
        when(privilegeRepository.findAllBySuperiorId(anyLong())).thenReturn(Collections.emptyList());

        List<PrivilegeVO> voList = privilegeService.subset(1L);
        assertEquals(Collections.emptyList(), voList);
    }

    @Test
    void modify() {
        when(privilegeRepository.findById(anyLong())).thenReturn(Optional.of(entity));
        when(privilegeRepository.existsByName("demo")).thenReturn(false);
        when(privilegeRepository.save(any(Privilege.class))).thenReturn(entity);

        dto.setName("demo");
        PrivilegeVO vo = privilegeService.modify(1L, dto);
        assertNotNull(vo);
        assertEquals("demo", vo.name());
        verify(privilegeRepository).save(any(Privilege.class));
    }

    @Test
    void modify_username_conflict() {
        when(privilegeRepository.findById(anyLong())).thenReturn(Optional.of(entity));
        when(privilegeRepository.existsByName("demo")).thenReturn(true);

        dto.setName("demo");
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> privilegeService.modify(1L, dto)
        );
        assertEquals("name already exists: demo", exception.getMessage());
    }

    @Test
    void tree() {
        when(privilegeRepository.findGroupPrivilegeIds()).thenReturn(List.of(1L, 2L, 3L));
        when(privilegeRepository.findGroupRolePrivilegeIds()).thenReturn(List.of(4L, 5L));
        when(privilegeRepository.findRolePrivilegeIds()).thenReturn(List.of(6L, 7L));

        List<TreeNode<Long>> nodes = privilegeService.tree();
        assertNotNull(nodes);
    }

    @Test
    void enable() {
        when(privilegeRepository.existsById(anyLong())).thenReturn(true);
        when(privilegeRepository.updateEnabledById(anyLong(), eq(true))).thenReturn(1);
        when(privilegeRepository.findById(1L)).thenReturn(Optional.of(entity));

        boolean enabled = privilegeService.enable(1L);
        assertTrue(enabled);
        verify(authoritySyncService).syncPrivilege(entity);
    }

    @Test
    void enable_not_found() {
        when(privilegeRepository.existsById(anyLong())).thenReturn(false);

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> privilegeService.enable(1L)
        );
        assertEquals("privilege not found: 1", exception.getMessage());
    }

    @Test
    void disable() {
        when(privilegeRepository.existsById(anyLong())).thenReturn(true);
        when(privilegeRepository.updateEnabledById(anyLong(), eq(false))).thenReturn(1);
        when(privilegeRepository.findById(1L)).thenReturn(Optional.of(entity));

        boolean disabled = privilegeService.disable(1L);
        assertTrue(disabled);
        verify(authoritySyncService).syncPrivilege(entity);
    }

    @Test
    void disable_not_found() {
        when(privilegeRepository.existsById(anyLong())).thenReturn(false);

        EntityNotFoundException exception = assertThrows(
                EntityNotFoundException.class,
                () -> privilegeService.disable(1L)
        );
        assertEquals("privilege not found: 1", exception.getMessage());
    }
}
