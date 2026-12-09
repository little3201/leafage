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
import top.leafage.hypervisor.logging.domain.vo.SchedulerLogVO;
import top.leafage.hypervisor.logging.service.SchedulerLogService;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

/**
 * scheduler log controller test
 *
 * @author wq li
 **/
@WithMockUser
@WebMvcTest(SchedulerLogController.class)
class SchedulerLogControllerTest {

    @Autowired
    private MockMvcTester mvc;

    @MockitoBean
    private SchedulerLogService schedulerLogService;

    private SchedulerLogVO vo;

    @BeforeEach
    void setUp() {
        vo = new SchedulerLogVO(1L, "test", Instant.now(), 232L, "RUNNING", Instant.now().plus(12, ChronoUnit.HOURS), "");
    }

    @Test
    void retrieve() {
        Page<SchedulerLogVO> voPage = new PageImpl<>(List.of(vo), Mockito.mock(PageRequest.class), 2L);

        Mockito.when(schedulerLogService.retrieve(ArgumentMatchers.anyInt(), ArgumentMatchers.anyInt(), ArgumentMatchers.eq("id"),
                ArgumentMatchers.anyBoolean(), ArgumentMatchers.anyString())).thenReturn(voPage);

        Assertions.assertThat(mvc.get().uri("/scheduler-logs")
                        .queryParam("page", "0")
                        .queryParam("size", "2")
                        .queryParam("sortBy", "id")
                        .queryParam("descending", "true")
                        .queryParam("filters", "scheduler:like:test")
                )
                .hasStatusOk()
                .bodyJson().extractingPath("$.content")
                .convertTo(InstanceOfAssertFactories.list(SchedulerLogVO.class))
                .hasSize(1)
                .element(0).satisfies(vo -> assertThat(vo.name()).isEqualTo("test"));

        Mockito.verify(schedulerLogService).retrieve(ArgumentMatchers.anyInt(), ArgumentMatchers.anyInt(), ArgumentMatchers.anyString(), ArgumentMatchers.anyBoolean(), ArgumentMatchers.anyString());
    }

    @Test
    void retrieve_error() {
        Mockito.when(schedulerLogService.retrieve(ArgumentMatchers.anyInt(), ArgumentMatchers.anyInt(), ArgumentMatchers.anyString(),
                ArgumentMatchers.anyBoolean(), ArgumentMatchers.anyString())).thenThrow(new RuntimeException());

        Assertions.assertThat(mvc.get().uri("/scheduler-logs")
                        .queryParam("page", "0")
                        .queryParam("size", "2")
                        .queryParam("sortBy", "id")
                        .queryParam("descending", "true")
                        .queryParam("filters", "scheduler:like:test")
                )
                .hasStatus5xxServerError();
    }

    @Test
    void fetch() {
        Mockito.when(schedulerLogService.fetch(ArgumentMatchers.anyLong())).thenReturn(vo);

        Assertions.assertThat(mvc.get().uri("/scheduler-logs/{id}", ArgumentMatchers.anyLong()))
                .hasStatusOk()
                .bodyJson()
                .convertTo(SchedulerLogVO.class)
                .satisfies(vo -> assertThat(vo.name()).isEqualTo("test"));
    }

    @Test
    void fetch_error() {
        Mockito.when(schedulerLogService.fetch(ArgumentMatchers.anyLong())).thenThrow(new RuntimeException());

        Assertions.assertThat(mvc.get().uri("/scheduler-logs/{id}", ArgumentMatchers.anyLong()))
                .hasStatus5xxServerError();
    }

    @Test
    void remove() {
        this.schedulerLogService.remove(ArgumentMatchers.anyLong());

        Assertions.assertThat(mvc.delete().uri("/scheduler-logs/{id}", ArgumentMatchers.anyLong()).with(csrf().asHeader()))
                .hasStatus(HttpStatus.NO_CONTENT);
    }

    @Test
    void remove_error() {
        Mockito.doThrow(new RuntimeException()).when(schedulerLogService).remove(ArgumentMatchers.anyLong());

        Assertions.assertThat(mvc.delete().uri("/scheduler-logs/{id}", ArgumentMatchers.anyLong()).with(csrf().asHeader()))
                .hasStatus5xxServerError();
    }

    @Test
    void clear() {
        this.schedulerLogService.clear();

        Assertions.assertThat(mvc.delete().uri("/scheduler-logs").with(csrf().asHeader()))
                .hasStatus(HttpStatus.NO_CONTENT);
    }

    @Test
    void clear_error() {
        Mockito.doThrow(new RuntimeException()).when(schedulerLogService).clear();

        Assertions.assertThat(mvc.delete().uri("/scheduler-logs").with(csrf().asHeader()))
                .hasStatus5xxServerError();
    }

}