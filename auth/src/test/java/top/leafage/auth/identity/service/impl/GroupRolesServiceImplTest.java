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
import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.test.util.ReflectionTestUtils;
import top.leafage.auth.identity.domain.Group;
import top.leafage.auth.identity.domain.GroupRoles;
import top.leafage.auth.identity.repository.GroupRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.when;
import static org.mockito.Mockito.verify;


/**
 * group roles service test
 *
 * @author wq li
 **/
@ExtendWith(MockitoExtension.class)
class GroupRolesServiceImplTest {

    @Mock
    private GroupRepository groupRepository;

    @Mock
    private UserAuthoritySyncService authoritySyncService;

    @InjectMocks
    private GroupRolesServiceImpl groupRolesService;

    private Group group;

    @BeforeEach
    void setUp() {
        group = new Group("test", null);
        group.setRoles(new HashSet<>(Set.of(new GroupRoles(AggregateReference.to(1L)))));
        ReflectionTestUtils.setField(group, "id", 1L);
    }

    @Test
    void roles() {
        when(groupRepository.findById(anyLong())).thenReturn(Optional.of(group));

        List<GroupRoles> roles = groupRolesService.roles(1L);
        assertEquals(1, roles.size());
        verify(groupRepository).findById(anyLong());
    }

    @Test
    void relation() {
        when(groupRepository.findById(anyLong())).thenReturn(Optional.of(group));
        when(groupRepository.save(any(Group.class))).thenReturn(group);

        List<GroupRoles> relation = groupRolesService.relation(1L, Set.of(2L));
        assertEquals(2, relation.size());
        verify(groupRepository).save(any(Group.class));
    }

    @Test
    void removeRelation() {
        when(groupRepository.findById(anyLong())).thenReturn(Optional.of(group));
        when(groupRepository.save(any(Group.class))).thenReturn(group);

        groupRolesService.removeRelation(1L, Set.of(1L));
        verify(groupRepository).save(any(Group.class));
    }
}
