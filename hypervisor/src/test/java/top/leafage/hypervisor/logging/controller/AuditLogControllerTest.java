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

package top.leafage.hypervisor.logging.controller;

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
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import top.leafage.hypervisor.logging.domain.AuditLog;
import top.leafage.hypervisor.logging.domain.vo.AuditLogVO;
import top.leafage.hypervisor.logging.service.AuditLogService;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

/**
 * audit log controller test
 *
 * @author wq li
 **/
@WithMockUser
@WebMvcTest(AuditLogController.class)
class AuditLogControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private AuditLogService auditLogService;

    private AuditLogVO vo;

    @BeforeEach
    void setUp() {
        vo = new AuditLogVO(1L, "test", "test", 1L, Map.of("id", "1"),
                Map.of("id", "1"), "127.0.0.1", AuditLog.Status.SUCCEED.name(), 2132L);
    }

    @Test
    void retrieve() {
        Page<AuditLogVO> voPage = new PageImpl<>(List.of(vo), Mockito.mock(PageRequest.class), 2L);

        Mockito.when(auditLogService.retrieve(ArgumentMatchers.anyInt(), ArgumentMatchers.anyInt(), ArgumentMatchers.eq("id"),
                ArgumentMatchers.anyBoolean(), ArgumentMatchers.anyString())).thenReturn(voPage);

        Assertions.assertThat(mvc.get().uri("/audit-logs")
                        .queryParam("page", "0")
                        .queryParam("size", "2")
                        .queryParam("sortBy", "id")
                        .queryParam("descending", "false")
                        .queryParam("filters", "url:like:test")
                )
                .hasStatusOk()
                .bodyJson().extractingPath("$.content")
                .convertTo(InstanceOfAssertFactories.list(AuditLogVO.class))
                .hasSize(1)
                .element(0).satisfies(vo -> assertThat(vo.action()).isEqualTo("test"));

        Mockito.verify(auditLogService).retrieve(ArgumentMatchers.anyInt(), ArgumentMatchers.anyInt(), ArgumentMatchers.anyString(), ArgumentMatchers.anyBoolean(), ArgumentMatchers.anyString());
    }

    @Test
    void retrieve_error() {
        Mockito.when(auditLogService.retrieve(ArgumentMatchers.anyInt(), ArgumentMatchers.anyInt(), ArgumentMatchers.eq("id"),
                ArgumentMatchers.anyBoolean(), ArgumentMatchers.anyString())).thenThrow(new RuntimeException());

        Assertions.assertThat(mvc.get().uri("/audit-logs")
                        .queryParam("page", "0")
                        .queryParam("size", "2")
                        .queryParam("sortBy", "id")
                        .queryParam("descending", "false")
                        .queryParam("filters", "url:like:test")
                )
                .hasStatus5xxServerError();
    }

    @Test
    void fetch() {
        Mockito.when(auditLogService.fetch(ArgumentMatchers.anyLong())).thenReturn(vo);

        Assertions.assertThat(mvc.get().uri("/audit-logs/{id}", ArgumentMatchers.anyLong()))
                .hasStatusOk()
                .bodyJson()
                .convertTo(AuditLogVO.class)
                .satisfies(vo -> assertThat(vo.action()).isEqualTo("test"));
    }

    @Test
    void fetch_error() {
        Mockito.when(auditLogService.fetch(ArgumentMatchers.anyLong())).thenThrow(new RuntimeException());

        Assertions.assertThat(mvc.get().uri("/audit-logs/{id}", ArgumentMatchers.anyLong()))
                .hasStatus5xxServerError();
    }

    @Test
    void remove() {
        this.auditLogService.remove(ArgumentMatchers.anyLong());

        Assertions.assertThat(mvc.delete().uri("/audit-logs/{id}", ArgumentMatchers.anyLong()).with(csrf().asHeader()))
                .hasStatus(HttpStatus.NO_CONTENT);
    }

    @Test
    void remove_error() {
        Mockito.doThrow(new RuntimeException()).when(auditLogService).remove(ArgumentMatchers.anyLong());

        Assertions.assertThat(mvc.delete().uri("/audit-logs/{id}", ArgumentMatchers.anyLong()).with(csrf().asHeader()))
                .hasStatus5xxServerError();
    }

}