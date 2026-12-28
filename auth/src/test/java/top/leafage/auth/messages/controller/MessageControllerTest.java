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

package top.leafage.auth.messages.controller;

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
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import tools.jackson.databind.json.JsonMapper;
import top.leafage.auth.messages.domain.Message;
import top.leafage.auth.messages.domain.dto.MessageDTO;
import top.leafage.auth.messages.domain.vo.MessageVO;
import top.leafage.auth.messages.service.MessageService;

import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

/**
 * message controller test
 *
 * @author wq li
 **/
@WithMockUser
@WebMvcTest(MessageController.class)
class MessageControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @Autowired
    private JsonMapper mapper;

    @MockitoBean
    private MessageService messageService;

    private MessageVO vo;

    private MessageDTO dto;

    @BeforeEach
    void setUp() {
        vo =  new MessageVO(1L, "test", "content", "notice", "admin",
                Message.Scope.ALL, List.of(), Message.Status.DRAFT, null);

        dto = new MessageDTO();
        dto.setTitle("test");
        dto.setBody("content");
        dto.setType("notice");
        dto.setScope(Message.Scope.ALL);
    }

    @Test
    void retrieve() {
        Page<MessageVO> voPage = new PageImpl<>(List.of(vo), Mockito.mock(PageRequest.class), 2L);

        Mockito.when(messageService.retrieve(ArgumentMatchers.anyInt(), ArgumentMatchers.anyInt(), ArgumentMatchers.eq("id"),
                ArgumentMatchers.anyBoolean(), ArgumentMatchers.anyString())).thenReturn(voPage);

        Assertions.assertThat(mvc.get().uri("/messages")
                        .queryParam("page", "0")
                        .queryParam("size", "2")
                        .queryParam("sortBy", "id")
                        .queryParam("descending", "true")
                        .queryParam("filters", "title:like:test")
                )
                .hasStatusOk()
                .bodyJson().extractingPath("$.content")
                .convertTo(InstanceOfAssertFactories.list(MessageVO.class))
                .hasSize(1)
                .element(0).satisfies(vo -> assertThat(vo.title()).isEqualTo("test"));

        Mockito.verify(messageService).retrieve(ArgumentMatchers.anyInt(), ArgumentMatchers.anyInt(), ArgumentMatchers.anyString(), ArgumentMatchers.anyBoolean(),
                ArgumentMatchers.eq("title:like:test,created_by:eq:user"));
    }

    @Test
    void retrieve_error() {
        Mockito.when(messageService.retrieve(ArgumentMatchers.anyInt(), ArgumentMatchers.anyInt(), ArgumentMatchers.anyString(),
                ArgumentMatchers.anyBoolean(), ArgumentMatchers.anyString())).thenThrow(new RuntimeException());

        Assertions.assertThat(mvc.get().uri("/messages")
                        .queryParam("page", "0")
                        .queryParam("size", "2")
                        .queryParam("sortBy", "id")
                        .queryParam("descending", "false")
                        .queryParam("filters", "title:like:test")
                )
                .hasStatus5xxServerError();
    }

    @Test
    void fetch() {
        Mockito.when(messageService.fetch(ArgumentMatchers.anyLong())).thenReturn(vo);

        Assertions.assertThat(mvc.get().uri("/messages/{id}", ArgumentMatchers.anyLong()))
                .hasStatusOk()
                .bodyJson()
                .convertTo(MessageVO.class)
                .satisfies(vo -> assertThat(vo.title()).isEqualTo("test"));
    }

    @Test
    void fetch_error() {
        Mockito.when(messageService.fetch(ArgumentMatchers.anyLong())).thenThrow(new RuntimeException());

        Assertions.assertThat(mvc.get().uri("/messages/{id}", ArgumentMatchers.anyLong()))
                .hasStatus5xxServerError();
    }

    @Test
    void create() {
        Mockito.when(messageService.create(ArgumentMatchers.any(MessageDTO.class))).thenReturn(vo);

        Assertions.assertThat(mvc.post().uri("/messages").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(dto)).with(csrf().asHeader())
                )
                .hasStatus(HttpStatus.CREATED)
                .bodyJson()
                .convertTo(MessageVO.class)
                .satisfies(vo -> assertThat(vo.title()).isEqualTo("test"));
    }

    @Test
    void create_error() {
        Mockito.when(messageService.create(ArgumentMatchers.any(MessageDTO.class))).thenThrow(new RuntimeException());

        Assertions.assertThat(mvc.post().uri("/messages").contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(dto)).with(csrf().asHeader())
                )
                .hasStatus5xxServerError();
    }

    @Test
    void modify() {
        Mockito.when(messageService.modify(ArgumentMatchers.anyLong(), ArgumentMatchers.any(MessageDTO.class))).thenReturn(vo);

        Assertions.assertThat(mvc.put().uri("/messages/{id}", 1L).contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(dto)).with(csrf().asHeader())
                )
                .hasStatus(HttpStatus.ACCEPTED)
                .bodyJson()
                .convertTo(MessageVO.class)
                .satisfies(vo -> assertThat(vo.title()).isEqualTo("test"));
    }

    @Test
    void modify_error() {
        Mockito.when(messageService.modify(ArgumentMatchers.anyLong(), ArgumentMatchers.any(MessageDTO.class))).thenThrow(new RuntimeException());

        Assertions.assertThat(mvc.put().uri("/messages/{id}", 1L).contentType(MediaType.APPLICATION_JSON)
                        .content(mapper.writeValueAsString(dto)).with(csrf().asHeader())
                )
                .hasStatus5xxServerError();
    }

    @Test
    void remove() {
        this.messageService.remove(ArgumentMatchers.anyLong());

        Assertions.assertThat(mvc.delete().uri("/messages/{id}", ArgumentMatchers.anyLong()).with(csrf().asHeader()))
                .hasStatus(HttpStatus.NO_CONTENT);
    }

    @Test
    void remove_error() {
        Mockito.doThrow(new RuntimeException()).when(messageService).remove(ArgumentMatchers.anyLong());

        Assertions.assertThat(mvc.delete().uri("/messages/{id}", ArgumentMatchers.anyLong()).with(csrf().asHeader()))
                .hasStatus5xxServerError();
    }

}