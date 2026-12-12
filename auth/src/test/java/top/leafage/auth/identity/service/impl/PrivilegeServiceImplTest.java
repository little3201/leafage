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
import org.springframework.data.domain.Page;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;
import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.data.relational.core.query.Query;
import org.springframework.test.util.ReflectionTestUtils;
import top.leafage.auth.identity.domain.Group;
import top.leafage.auth.identity.domain.GroupPrivilegeActions;
import top.leafage.auth.identity.domain.GroupPrivileges;
import top.leafage.auth.identity.domain.GroupRoles;
import top.leafage.auth.identity.domain.Privilege;
import top.leafage.auth.identity.domain.User;
import top.leafage.auth.identity.domain.UserRoles;
import top.leafage.auth.identity.domain.RolePrivilegeActions;
import top.leafage.auth.identity.domain.RolePrivileges;
import top.leafage.auth.identity.domain.dto.PrivilegeDTO;
import top.leafage.auth.identity.domain.vo.PrivilegeVO;
import top.leafage.auth.identity.repository.GroupPrivilegesRepository;
import top.leafage.auth.identity.repository.GroupRepository;
import top.leafage.auth.identity.repository.PrivilegeRepository;
import top.leafage.auth.identity.repository.RolePrivilegesRepository;
import top.leafage.auth.identity.repository.UserRepository;
import top.leafage.common.data.core.domain.TreeNode;

import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.when;
import static org.mockito.Mockito.verify;


/**
 * privilege service test
 *
 * @author wq li
 **/
@ExtendWith(MockitoExtension.class)
class PrivilegeServiceImplTest {

    @Mock
    private GroupRepository groupRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserAuthoritySyncService authoritySyncService;

    @Mock
    private JdbcAggregateTemplate jdbcAggregateTemplate;

    @Mock
    private RolePrivilegesRepository rolePrivilegesRepository;

    @Mock
    private PrivilegeRepository privilegeRepository;

    @Mock
    private GroupPrivilegesRepository groupPrivilegesRepository;

    @InjectMocks
    private PrivilegeServiceImpl privilegeService;

    private PrivilegeDTO dto;
    private Privilege entity;

    @BeforeEach
    void init() {
        dto = new PrivilegeDTO();
        dto.setName("test");
        dto.setIcon("test");
        dto.setPath("/test");
        dto.setSuperiorId(1L);

        entity = PrivilegeDTO.toEntity(dto);
        ReflectionTestUtils.setField(entity, "id", 1L);
    }

    @Test
    void retrieve() {
        when(jdbcAggregateTemplate.findAll(any(Query.class), eq(Privilege.class)))
                .thenReturn(List.of(entity));

        when(jdbcAggregateTemplate.count(any(Query.class), eq(Privilege.class)))
                .thenReturn(1L);

        Page<PrivilegeVO> voPage = privilegeService.retrieve(0, 2, "id", true, null);
        assertEquals(1, voPage.getTotalElements());
        assertEquals(1, voPage.getContent().size());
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
        Group group = new Group("group", null);
        ReflectionTestUtils.setField(group, "id", 1L);
        group.setRoles(Set.of(new GroupRoles(AggregateReference.to(2L))));

        when(groupRepository.findAllByMemberUsername("test")).thenReturn(List.of(group));
        when(groupPrivilegesRepository.findAllByGroupId(1L))
                .thenReturn(List.of(new GroupPrivileges(1L, 10L, Set.of(new GroupPrivilegeActions("view")))));
        when(rolePrivilegesRepository.findAllByRoleId(2L))
                .thenReturn(List.of(new RolePrivileges(2L, 10L, Set.of(new RolePrivilegeActions("edit")))));
        User user = new User("test", "password", "test", "test@example.com");
        user.setRoles(Set.of(new UserRoles(2L)));
        when(userRepository.findByUsername("test")).thenReturn(Optional.of(user));

        Privilege privilege = new Privilege();
        privilege.setName("privilege");
        privilege.setEnabled(true);
        ReflectionTestUtils.setField(privilege, "id", 10L);
        when(privilegeRepository.findAllById(any())).thenReturn(List.of(privilege));

        List<TreeNode<Long>> nodes = privilegeService.tree("test");
        assertNotNull(nodes);
        assertEquals(1, nodes.size());
        assertEquals(Set.of("view", "edit"), nodes.getFirst().getMeta().get("actions"));
    }

    @Test
    void enable() {
        when(privilegeRepository.existsById(anyLong())).thenReturn(true);
        when(privilegeRepository.updateEnabledById(anyLong())).thenReturn(1);

        boolean enabled = privilegeService.enable(1L);
        assertTrue(enabled);
    }

    @Test
    void enable_not_found() {
        when(privilegeRepository.existsById(anyLong())).thenReturn(false);

        NoSuchElementException exception = assertThrows(
                NoSuchElementException.class,
                () -> privilegeService.enable(1L)
        );
        assertEquals("privilege not found: 1", exception.getMessage());
    }
}
