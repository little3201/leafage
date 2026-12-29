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

package top.leafage.hypervisor.platform.controller;

import org.assertj.core.api.Assertions;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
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
import top.leafage.hypervisor.ImportTestUtils;
import top.leafage.hypervisor.platform.domain.dto.DictionaryDTO;
import top.leafage.hypervisor.platform.domain.vo.DictionaryVO;
import top.leafage.hypervisor.platform.service.DictionaryService;

import java.util.List;
import java.util.NoSuchElementException;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

/**
 * dictionary controller test
 *
 * @author wq li
 **/
@WithMockUser
@WebMvcTest(DictionaryController.class)
class DictionaryControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private JsonMapper mapper;

    @MockitoBean
    private DictionaryService dictionaryService;

    private DictionaryVO vo;

    private DictionaryDTO dto;

    @BeforeEach
    void setUp() {
        vo = new DictionaryVO(1L, "test", null, 2L, true);

        dto = new DictionaryDTO();
        dto.setName("gender");
        dto.setSuperiorId(1L);
    }

    @Test
    void retrieve() {
        Page<DictionaryVO> voPage = new PageImpl<>(List.of(vo), Mockito.mock(PageRequest.class), 2L);

        Mockito.when(dictionaryService.retrieve(ArgumentMatchers.anyInt(), ArgumentMatchers.anyInt(), ArgumentMatchers.anyString(),
                ArgumentMatchers.anyBoolean(), ArgumentMatchers.anyString())).thenReturn(voPage);

        Assertions.assertThat(mvc.get().uri("/dictionaries")
                        .queryParam("page", "0")
                        .queryParam("size", "2")
                        .queryParam("sortBy", "id")
                        .queryParam("descending", "false")
                        .queryParam("filters", "name:like:test")
                )
                .hasStatusOk()
                .bodyJson().extractingPath("$.content")
                .convertTo(InstanceOfAssertFactories.list(DictionaryVO.class))
                .hasSize(1)
                .element(0).satisfies(vo -> assertThat(vo.name()).isEqualTo("test"));

        Mockito.verify(dictionaryService).retrieve(ArgumentMatchers.anyInt(), ArgumentMatchers.anyInt(), ArgumentMatchers.anyString(), ArgumentMatchers.anyBoolean(), ArgumentMatchers.anyString());
    }

    @Test
    void retrieve_error() {
        Mockito.when(dictionaryService.retrieve(ArgumentMatchers.anyInt(), ArgumentMatchers.anyInt(), ArgumentMatchers.eq("id"),
                ArgumentMatchers.anyBoolean(), ArgumentMatchers.anyString())).thenThrow(new RuntimeException());

        Assertions.assertThat(mvc.get().uri("/dictionaries")
                        .queryParam("page", "0")
                        .queryParam("size", "2")
                        .queryParam("sortBy", "id")
                        .queryParam("descending", "false")
                        .queryParam("filters", "name:like:test")
                )
                .hasStatus5xxServerError();
    }

    @Test
    void subset() {
        Mockito.when(dictionaryService.subset(ArgumentMatchers.anyLong())).thenReturn(List.of(vo));

        Assertions.assertThat(mvc.get().uri("/dictionaries/subset")
                        .param("id", "2"))
                .hasStatusOk()
                .bodyJson()
                .convertTo(InstanceOfAssertFactories.list(DictionaryVO.class))
                .hasSize(1)
                .element(0).satisfies(vo -> assertThat(vo.name()).isEqualTo("test"));
    }

    @Test
    void subset_error() {
        Mockito.when(dictionaryService.subset(ArgumentMatchers.anyLong())).thenThrow(new RuntimeException());

        Assertions.assertThat(mvc.get().uri("/dictionaries/subset")
                        .param("id", "2"))
                .hasStatus5xxServerError();
    }

    @Test
    void fetch() {
        Mockito.when(dictionaryService.fetch(ArgumentMatchers.anyLong())).thenReturn(vo);

        Assertions.assertThat(mvc.get().uri("/dictionaries/{id}", ArgumentMatchers.anyLong()))
                .hasStatusOk()
                .bodyJson()
                .convertTo(DictionaryVO.class)
                .satisfies(vo -> assertThat(vo.name()).isEqualTo("test"));
    }

    @Test
    void fetch_error() {
        Mockito.when(dictionaryService.fetch(ArgumentMatchers.anyLong())).thenThrow(new NoSuchElementException());

        Assertions.assertThat(mvc.get().uri("/dictionaries/{id}", ArgumentMatchers.anyLong()))
                .hasStatus(HttpStatus.NOT_FOUND);
    }

    @Test
    void create() {
        Mockito.when(dictionaryService.create(ArgumentMatchers.any(DictionaryDTO.class))).thenReturn(vo);

        Assertions.assertThat(mvc.post().uri("/dictionaries").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(dto)).with(csrf().asHeader()))
                .hasStatus(HttpStatus.CREATED)
                .bodyJson()
                .convertTo(DictionaryVO.class)
                .satisfies(vo -> assertThat(vo.name()).isEqualTo("test"));
    }

    @Test
    void create_error() {
        Mockito.when(dictionaryService.create(ArgumentMatchers.any(DictionaryDTO.class))).thenThrow(new RuntimeException());

        Assertions.assertThat(mvc.post().uri("/dictionaries").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(dto)).with(csrf().asHeader()))
                .hasStatus5xxServerError();
    }

    @Test
    void modify() {
        Mockito.when(dictionaryService.modify(ArgumentMatchers.anyLong(), ArgumentMatchers.any(DictionaryDTO.class))).thenReturn(vo);

        Assertions.assertThat(mvc.put().uri("/dictionaries/{id}", 1L).contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(dto)).with(csrf().asHeader()))
                .hasStatus(HttpStatus.ACCEPTED)
                .bodyJson()
                .convertTo(DictionaryVO.class)
                .satisfies(vo -> assertThat(vo.name()).isEqualTo("test"));
    }

    @Test
    void modify_error() {
        Mockito.when(dictionaryService.modify(ArgumentMatchers.anyLong(), ArgumentMatchers.any(DictionaryDTO.class))).thenThrow(new RuntimeException());

        Assertions.assertThat(mvc.put().uri("/dictionaries/{id}", ArgumentMatchers.anyLong()).contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(dto)).with(csrf().asHeader()))
                .hasStatus5xxServerError();
    }

    @Test
    void remove() {
        this.dictionaryService.remove(ArgumentMatchers.anyLong());

        Assertions.assertThat(mvc.delete().uri("/dictionaries/{id}", ArgumentMatchers.anyLong()).with(csrf().asHeader()))
                .hasStatus(HttpStatus.NO_CONTENT);
    }

    @Test
    void enable() {
        Mockito.when(dictionaryService.enable(ArgumentMatchers.anyLong())).thenReturn(true);

        Assertions.assertThat(mvc.patch().uri("/dictionaries/{id}/enable", ArgumentMatchers.anyLong()).with(csrf().asHeader()))
                .hasStatusOk();
    }

    @Test
    void importFromFile() {
        Mockito.when(dictionaryService.createAll(ArgumentMatchers.anyList())).thenReturn(List.of(vo));

        MockMultipartFile file = new MockMultipartFile("file", "test.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", ImportTestUtils.createMinimalXlsxBytes());
        Assertions.assertThat(mvc.post().uri("/dictionaries/import").multipart().file(file).with(csrf().asHeader()))
                .hasStatusOk()
                .bodyJson()
                .convertTo(InstanceOfAssertFactories.list(DictionaryVO.class))
                .hasSize(1)
                .element(0).satisfies(vo -> assertThat(vo.name()).isEqualTo("test"));
    }

}