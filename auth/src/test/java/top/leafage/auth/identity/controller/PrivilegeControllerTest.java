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
import tools.jackson.databind.json.JsonMapper;
import top.leafage.auth.identity.domain.dto.PrivilegeDTO;
import top.leafage.auth.identity.domain.vo.PrivilegeVO;
import top.leafage.auth.identity.service.PrivilegeService;
import top.leafage.common.data.core.domain.TreeNode;

import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.when;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static top.leafage.auth.ImportTestUtils.createMinimalXlsxBytes;

/**
 * Privilege controller test
 *
 * @author wq li
 **/
@WithMockUser
@WebMvcTest(PrivilegeController.class)
class PrivilegeControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private JsonMapper mapper;

    @MockitoBean
    private PrivilegeService privilegeService;

    private PrivilegeVO vo;

    private PrivilegeDTO dto;

    @BeforeEach
    void setUp() {
        vo = new PrivilegeVO(1L, "test", null, "test", "test", "#", Set.of("create,modify"), true, 0);

        dto = new PrivilegeDTO();
        dto.setName("test");
        dto.setRedirect("redirect");
        dto.setPath("/test");
        dto.setComponent("#");
        dto.setSuperiorId(1L);
    }

    @Test
    void retrieve() {
        Page<PrivilegeVO> voPage = new PageImpl<>(List.of(vo), mock(PageRequest.class), 2L);

        when(privilegeService.retrieve(anyInt(), anyInt(), anyString(),
                anyBoolean(), anyString())).thenReturn(voPage);

        assertThat(mvc.get().uri("/privileges")
                .queryParam("page", "0")
                .queryParam("size", "2")
                .queryParam("sortBy", "id")
                .queryParam("descending", "false")
                .queryParam("filters", "name:like:test")
        )
                .hasStatusOk()
                .bodyJson().extractingPath("$.content")
                .convertTo(InstanceOfAssertFactories.list(PrivilegeVO.class))
                .hasSize(1)
                .element(0).satisfies(vo -> assertThat(vo.name()).isEqualTo("test"));

        verify(privilegeService).retrieve(anyInt(), anyInt(), anyString(), anyBoolean(), anyString());
    }

    @Test
    void retrieve_error() {
        when(privilegeService.retrieve(anyInt(), anyInt(), anyString(),
                anyBoolean(), anyString())).thenThrow(new RuntimeException());

        assertThat(mvc.get().uri("/privileges")
                .queryParam("page", "0")
                .queryParam("size", "2")
                .queryParam("sortBy", "id")
                .queryParam("descending", "true")
                .queryParam("filters", "name:like:test")
        )
                .hasStatus5xxServerError();
    }

    @Test
    void fetch() {
        when(privilegeService.fetch(anyLong())).thenReturn(vo);

        assertThat(mvc.get().uri("/privileges/{id}", anyLong()))
                .hasStatusOk()
                .bodyJson()
                .convertTo(PrivilegeVO.class)
                .satisfies(vo -> assertThat(vo.name()).isEqualTo("test"));
    }

    @Test
    void fetch_error() {
        when(privilegeService.fetch(anyLong())).thenThrow(new RuntimeException());

        assertThat(mvc.get().uri("/privileges/{id}", anyLong()))
                .hasStatus5xxServerError();
    }

    @Test
    void subset() {
        when(privilegeService.subset(anyLong())).thenReturn(List.of(vo));

        assertThat(mvc.get().uri("/privileges/{id}/subset", anyLong()))
                .hasStatusOk()
                .bodyJson()
                .convertTo(InstanceOfAssertFactories.list(PrivilegeVO.class))
                .hasSize(1)
                .element(0).satisfies(vo -> assertThat(vo.name()).isEqualTo("test"));
    }

    @Test
    void modify() {
        when(privilegeService.modify(anyLong(), any(PrivilegeDTO.class))).thenReturn(vo);

        assertThat(mvc.put().uri("/privileges/{id}", 1L).contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(dto)).with(csrf().asHeader()))
                .hasStatus(HttpStatus.ACCEPTED)
                .bodyJson()
                .convertTo(PrivilegeVO.class)
                .satisfies(vo -> assertThat(vo.name()).isEqualTo("test"));
    }

    @Test
    void modify_error() {
        when(privilegeService.modify(anyLong(), any(PrivilegeDTO.class))).thenThrow(new RuntimeException());

        assertThat(mvc.put().uri("/privileges/{id}", anyLong()).contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(dto)).with(csrf().asHeader()))
                .hasStatus5xxServerError();
    }

    @Test
    void tree() {
        TreeNode<Long> treeNode = TreeNode.withId(1L).name("test").build();
        when(privilegeService.tree()).thenReturn(Collections.singletonList(treeNode));

        assertThat(mvc.get().uri("/privileges/tree"))
                .hasStatusOk()
                .bodyJson().extractingPath("$[0].name").isEqualTo("test");
    }

    @Test
    void tree_error() {
        when(privilegeService.tree()).thenThrow(new RuntimeException());

        assertThat(mvc.get().uri("/privileges/tree"))
                .hasStatus5xxServerError();
    }

    @Test
    void enable() {
        when(privilegeService.enable(anyLong())).thenReturn(true);

        assertThat(mvc.patch().uri("/privileges/{id}/enable", anyLong()).with(csrf().asHeader()))
                .hasStatusOk();
    }

    @Test
    void disable() {
        when(privilegeService.disable(anyLong())).thenReturn(true);

        assertThat(mvc.patch().uri("/privileges/{id}/disable", anyLong()).with(csrf().asHeader()))
                .hasStatusOk();
    }

    @Test
    void disable_error() {
        when(privilegeService.disable(anyLong())).thenThrow(new RuntimeException());

        assertThat(mvc.patch().uri("/privileges/{id}/disable", anyLong()).with(csrf().asHeader()))
                .hasStatus5xxServerError();
    }

    @Test
    void importFromFile() {
        when(privilegeService.createAll(anyList())).thenReturn(List.of(vo));

        MockMultipartFile file = new MockMultipartFile("file", "test.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", createMinimalXlsxBytes());
        assertThat(mvc.post().uri("/privileges/import").multipart().file(file).with(csrf().asHeader()))
                .hasStatusOk()
                .bodyJson()
                .convertTo(InstanceOfAssertFactories.list(PrivilegeVO.class))
                .hasSize(1)
                .element(0).satisfies(vo -> assertThat(vo.name()).isEqualTo("test"));
    }

}
