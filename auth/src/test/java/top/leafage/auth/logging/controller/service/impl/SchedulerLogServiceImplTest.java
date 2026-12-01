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

package top.leafage.auth.logging.controller.service.impl;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;
import org.springframework.data.relational.core.query.Query;
import top.leafage.auth.logging.domain.SchedulerLog;
import top.leafage.auth.logging.domain.vo.SchedulerLogVO;
import top.leafage.auth.logging.repository.SchedulerLogRepository;
import top.leafage.auth.logging.service.impl.SchedulerLogServiceImpl;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * scheduler log service test
 *
 * @author wq li
 **/
@ExtendWith(MockitoExtension.class)
class SchedulerLogServiceImplTest {

    @Mock
    private SchedulerLogRepository schedulerLogRepository;

    @Mock
    private JdbcAggregateTemplate jdbcAggregateTemplate;

    @InjectMocks
    private SchedulerLogServiceImpl schedulerLogService;

    private SchedulerLog entity;

    @BeforeEach
    void setUp() {
        entity = new SchedulerLog();
        entity.setName("test");
        entity.setStartTime(Instant.now());
        entity.setStatus(SchedulerLog.ScheduleStatus.RUNNING);
        entity.setRecord("description");
    }

    @Test
    void retrieve() {
        Mockito.when(jdbcAggregateTemplate.findAll(ArgumentMatchers.any(Query.class), ArgumentMatchers.eq(SchedulerLog.class)))
                .thenReturn(List.of(entity));

        Mockito.when(jdbcAggregateTemplate.count(ArgumentMatchers.any(Query.class), ArgumentMatchers.eq(SchedulerLog.class)))
                .thenReturn(1L);

        Page<SchedulerLogVO> voPage = schedulerLogService.retrieve(0, 2, "id", true, "name:eq:test");
        Assertions.assertEquals(1, voPage.getTotalElements());
        Assertions.assertEquals(1, voPage.getContent().size());
    }

    @Test
    void fetch() {
        Mockito.when(schedulerLogRepository.findById(ArgumentMatchers.anyLong())).thenReturn(Optional.of(entity));

        SchedulerLogVO vo = schedulerLogService.fetch(ArgumentMatchers.anyLong());
        Assertions.assertNotNull(vo);
        assertEquals("test", vo.name());
        Mockito.verify(schedulerLogRepository).findById(ArgumentMatchers.anyLong());
    }

    @Test
    void fetch_not_found() {
        Mockito.when(schedulerLogRepository.findById(ArgumentMatchers.anyLong())).thenReturn(Optional.empty());

        NoSuchElementException exception = Assertions.assertThrows(
                NoSuchElementException.class,
                () -> schedulerLogService.fetch(ArgumentMatchers.anyLong())
        );
        Assertions.assertEquals("scheduler log not found: 0", exception.getMessage());
        Mockito.verify(schedulerLogRepository).findById(ArgumentMatchers.anyLong());
    }

    @Test
    void remove() {
        Mockito.when(schedulerLogRepository.existsById(ArgumentMatchers.anyLong())).thenReturn(true);
        schedulerLogService.remove(1L);

        Mockito.verify(schedulerLogRepository).deleteById(ArgumentMatchers.anyLong());
    }

    @Test
    void remove_not_found() {
        Mockito.when(schedulerLogRepository.existsById(ArgumentMatchers.anyLong())).thenReturn(false);

        NoSuchElementException exception = Assertions.assertThrows(
                NoSuchElementException.class,
                () -> schedulerLogService.remove(ArgumentMatchers.anyLong())
        );
        Assertions.assertEquals("scheduler log not found: 0", exception.getMessage());
    }

    @Test
    void clear() {
        schedulerLogService.clear();

        Mockito.verify(schedulerLogRepository).deleteAll();
    }

}