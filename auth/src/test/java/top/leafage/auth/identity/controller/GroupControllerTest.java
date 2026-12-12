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

package top.leafage.auth.identity.controller;

import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import tools.jackson.databind.ObjectMapper;
import top.leafage.auth.identity.domain.dto.GroupDTO;
import top.leafage.auth.identity.domain.dto.PrivilegeActionsDTO;
import top.leafage.auth.identity.domain.vo.GroupVO;
import top.leafage.auth.identity.domain.vo.PrivilegeActionsVO;
import top.leafage.auth.identity.domain.vo.RoleVO;
import top.leafage.auth.identity.domain.vo.UserVO;
import top.leafage.auth.identity.service.GroupService;
import top.leafage.common.data.core.domain.TreeNode;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.when;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static top.leafage.auth.ImportTestUtils.createMinimalXlsxBytes;

/**
 * group controller test
 *
 * @author wq li
 **/
@WithMockUser
@WebMvcTest(GroupController.class)
class GroupControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private ObjectMapper mapper;

    @MockitoBean
    private GroupService groupService;

    private GroupVO vo;
    private GroupDTO dto;

    @BeforeEach
    void setUp() {
        vo = new GroupVO(1L, "test", 1L, true);

        dto = new GroupDTO();
        dto.setName("test");
        dto.setSuperiorId(1L);
    }

    @Test
    void retrieve() {
        Page<GroupVO> voPage = new PageImpl<>(List.of(vo), mock(PageRequest.class), 2L);
        when(groupService.retrieve(anyInt(), anyInt(), anyString(), anyBoolean(), anyString())).thenReturn(voPage);

        assertThat(mvc.get().uri("/groups")
                .queryParam("page", "0")
                .queryParam("size", "2")
                .queryParam("sortBy", "id")
                .queryParam("descending", "false")
                .queryParam("filters", "")
        )
                .hasStatusOk()
                .bodyJson().extractingPath("$.content")
                .convertTo(InstanceOfAssertFactories.list(GroupVO.class))
                .hasSize(1)
                .element(0).satisfies(item -> assertThat(item.name()).isEqualTo("test"));

        verify(groupService).retrieve(anyInt(), anyInt(), anyString(), anyBoolean(), anyString());
    }

    @Test
    void tree() {
        TreeNode<Long> treeNode = TreeNode.withId(1L).name("test").build();
        when(groupService.tree()).thenReturn(List.of(treeNode));

        assertThat(mvc.get().uri("/groups/tree"))
                .hasStatusOk()
                .bodyJson().extractingPath("$[0].name").isEqualTo("test");
    }

    @Test
    void fetch() {
        when(groupService.fetch(anyLong())).thenReturn(vo);

        assertThat(mvc.get().uri("/groups/{id}", anyLong()))
                .hasStatusOk()
                .bodyJson().convertTo(GroupVO.class)
                .satisfies(item -> assertThat(item.name()).isEqualTo("test"));
    }

    @Test
    void create() {
        when(groupService.create(any(GroupDTO.class))).thenReturn(vo);

        assertThat(mvc.post().uri("/groups").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(dto)).with(csrf().asHeader()))
                .hasStatus(HttpStatus.CREATED)
                .bodyJson().convertTo(GroupVO.class)
                .satisfies(item -> assertThat(item.name()).isEqualTo("test"));
    }

    @Test
    void modify() {
        when(groupService.modify(anyLong(), any(GroupDTO.class))).thenReturn(vo);

        assertThat(mvc.put().uri("/groups/{id}", 1L).contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(dto)).with(csrf().asHeader()))
                .hasStatus(HttpStatus.ACCEPTED)
                .bodyJson().convertTo(GroupVO.class)
                .satisfies(item -> assertThat(item.name()).isEqualTo("test"));
    }

    @Test
    void remove() {
        groupService.remove(anyLong());

        assertThat(mvc.delete().uri("/groups/{id}", anyLong()).with(csrf().asHeader()))
                .hasStatus(HttpStatus.NO_CONTENT);
    }

    @Test
    void enable() {
        when(groupService.enable(anyLong())).thenReturn(true);

        assertThat(mvc.patch().uri("/groups/{id}/enable", anyLong()).with(csrf().asHeader()))
                .hasStatusOk();
    }

    @Test
    void disable() {
        when(groupService.disable(anyLong())).thenReturn(true);

        assertThat(mvc.patch().uri("/groups/{id}/disable", anyLong()).with(csrf().asHeader()))
                .hasStatusOk();
    }

    @Test
    void importFromFile() {
        when(groupService.createAll(anyList())).thenReturn(List.of(vo));

        MockMultipartFile file = new MockMultipartFile("file", "test.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", createMinimalXlsxBytes());
        assertThat(mvc.post().uri("/groups/import").multipart().file(file).with(csrf().asHeader()))
                .hasStatusOk()
                .bodyJson().convertTo(InstanceOfAssertFactories.list(GroupVO.class))
                .hasSize(1);
    }

    @Test
    void members() {
        when(groupService.members(1L)).thenReturn(List.of(
                new UserVO(1L, "test", "Test", "test@example.com", List.of(), true)));

        assertThat(mvc.get().uri("/groups/{id}/members", 1L))
                .hasStatusOk()
                .body().isNotNull();
    }

    @Test
    void addMembers() {
        assertThat(mvc.patch().uri("/groups/{id}/members", 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Set.of("test")))
                .with(csrf().asHeader())
        )
                .hasStatusOk();

        verify(groupService).addMembers(1L, Set.of("test"));
    }

    @Test
    void removeMembers() {
        groupService.removeMembers(anyLong(), anySet());

        assertThat(mvc.delete().uri("/groups/{id}/members", 1L)
                .queryParam("usernames", "test")
                .with(csrf().asHeader())
        )
                .hasStatus(HttpStatus.NO_CONTENT);
    }

    @Test
    void roles() {
        when(groupService.roles(1L)).thenReturn(List.of(new RoleVO(1L, "role", "ROLE", false, true)));

        assertThat(mvc.get().uri("/groups/{id}/roles", 1L))
                .hasStatusOk()
                .body().isNotNull();
    }

    @Test
    void addRoles() {
        assertThat(mvc.patch().uri("/groups/{id}/roles", 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(Set.of(1L)))
                .with(csrf().asHeader())
        )
                .hasStatusOk();

        verify(groupService).addRoles(1L, Set.of(1L));
    }

    @Test
    void removeRoles() {
        groupService.removeRoles(anyLong(), anySet());

        assertThat(mvc.delete().uri("/groups/{id}/roles", 1L)
                .queryParam("roleIds", "1")
                .with(csrf().asHeader())
        )
                .hasStatus(HttpStatus.NO_CONTENT);
    }

    @Test
    void authorize() {
        PrivilegeActionsDTO actions = new PrivilegeActionsDTO();
        actions.setPrivilegeId(1L);
        actions.setActions(Set.of("create"));

        assertThat(mvc.patch().uri("/groups/{id}/privileges", 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(List.of(actions)))
                .with(csrf().asHeader())
        )
                .hasStatusOk();

        verify(groupService).authorize(eq(1L), anyList());
    }

    @Test
    void privileges() {
        when(groupService.privileges(1L))
                .thenReturn(List.of(new PrivilegeActionsVO(1L, 1L, Set.of("create"))));

        assertThat(mvc.get().uri("/groups/{id}/privileges", 1L))
                .hasStatusOk()
                .body().isNotNull();
    }

    @Test
    void removePrivilege() {
        groupService.removePrivilege(anyLong(), anyLong(), anyString());

        assertThat(mvc.delete().uri("/groups/{id}/privileges/{privilegeId}", 1L, 1L)
                .queryParam("action", "create")
                .with(csrf().asHeader())
        )
                .hasStatus(HttpStatus.NO_CONTENT);
    }
}
