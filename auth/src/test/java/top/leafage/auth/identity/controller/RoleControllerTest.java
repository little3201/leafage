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
import top.leafage.auth.identity.domain.dto.PrivilegeActionsDTO;
import top.leafage.auth.identity.domain.dto.RoleDTO;
import top.leafage.auth.identity.domain.vo.PrivilegeActionsVO;
import top.leafage.auth.identity.domain.vo.RoleVO;
import top.leafage.auth.identity.service.RoleService;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.when;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static top.leafage.auth.ImportTestUtils.createMinimalXlsxBytes;

/**
 * role controller test
 *
 * @author wq li
 **/
@WithMockUser
@WebMvcTest(RoleController.class)
class RoleControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private ObjectMapper mapper;

    @MockitoBean
    private RoleService roleService;

    private RoleVO vo;
    private RoleDTO dto;

    @BeforeEach
    void setUp() {
        vo = new RoleVO(1L, "test", "TEST", false, true);

        dto = new RoleDTO();
        dto.setName("test");
    }

    @Test
    void retrieve() {
        Page<RoleVO> voPage = new PageImpl<>(List.of(vo), mock(PageRequest.class), 2L);
        when(roleService.retrieve(anyInt(), anyInt(), anyString(), anyBoolean(), anyString())).thenReturn(voPage);

        assertThat(mvc.get().uri("/roles")
                .queryParam("page", "0")
                .queryParam("size", "2")
                .queryParam("sortBy", "id")
                .queryParam("descending", "false")
                .queryParam("filters", "name:like:test")
        )
                .hasStatusOk()
                .bodyJson().extractingPath("$.content")
                .convertTo(InstanceOfAssertFactories.list(RoleVO.class))
                .hasSize(1)
                .element(0).satisfies(item -> assertThat(item.name()).isEqualTo("test"));

        verify(roleService).retrieve(anyInt(), anyInt(), anyString(), anyBoolean(), anyString());
    }

    @Test
    void fetch() {
        when(roleService.fetch(anyLong())).thenReturn(vo);

        assertThat(mvc.get().uri("/roles/{id}", anyLong()))
                .hasStatusOk()
                .bodyJson().convertTo(RoleVO.class)
                .satisfies(item -> assertThat(item.name()).isEqualTo("test"));
    }

    @Test
    void create() {
        when(roleService.create(any(RoleDTO.class))).thenReturn(vo);

        assertThat(mvc.post().uri("/roles").contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(dto)).with(csrf().asHeader()))
                .hasStatus(HttpStatus.CREATED)
                .bodyJson().convertTo(RoleVO.class)
                .satisfies(item -> assertThat(item.name()).isEqualTo("test"));
    }

    @Test
    void modify() {
        when(roleService.modify(anyLong(), any(RoleDTO.class))).thenReturn(vo);

        assertThat(mvc.put().uri("/roles/{id}", 1L).contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(dto)).with(csrf().asHeader()))
                .hasStatus(HttpStatus.ACCEPTED)
                .bodyJson().convertTo(RoleVO.class)
                .satisfies(item -> assertThat(item.name()).isEqualTo("test"));
    }

    @Test
    void remove() {
        roleService.remove(anyLong());

        assertThat(mvc.delete().uri("/roles/{id}", anyLong()).with(csrf().asHeader()))
                .hasStatus(HttpStatus.NO_CONTENT);
    }

    @Test
    void enable() {
        when(roleService.enable(anyLong())).thenReturn(true);

        assertThat(mvc.patch().uri("/roles/{id}/enable", anyLong()).with(csrf().asHeader()))
                .hasStatusOk();
    }

    @Test
    void disable() {
        when(roleService.disable(anyLong())).thenReturn(true);

        assertThat(mvc.patch().uri("/roles/{id}/disable", anyLong()).with(csrf().asHeader()))
                .hasStatusOk();
    }

    @Test
    void importFromFile() {
        when(roleService.createAll(anyList())).thenReturn(List.of(vo));

        MockMultipartFile file = new MockMultipartFile("file", "test.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", createMinimalXlsxBytes());
        assertThat(mvc.post().uri("/roles/import").multipart().file(file).with(csrf().asHeader()))
                .hasStatusOk()
                .bodyJson().convertTo(InstanceOfAssertFactories.list(RoleVO.class))
                .hasSize(1);
    }

    @Test
    void authorize() {
        PrivilegeActionsDTO actions = new PrivilegeActionsDTO();
        actions.setPrivilegeId(1L);
        actions.setActions(Set.of("create"));

        assertThat(mvc.patch().uri("/roles/{id}/privileges", 1L)
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(List.of(actions)))
                .with(csrf().asHeader())
        )
                .hasStatusOk();

        verify(roleService).authorize(eq(1L), anyList());
    }

    @Test
    void privileges() {
        when(roleService.privileges(1L))
                .thenReturn(List.of(new PrivilegeActionsVO(1L, 1L, Set.of("create"))));

        assertThat(mvc.get().uri("/roles/{id}/privileges", 1L))
                .hasStatusOk()
                .body().isNotNull();
    }
}
