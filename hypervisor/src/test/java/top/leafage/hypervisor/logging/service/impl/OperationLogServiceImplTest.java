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

package top.leafage.hypervisor.logging.service.impl;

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
import top.leafage.hypervisor.logging.domain.OperationLog;
import top.leafage.hypervisor.logging.domain.vo.OperationLogVO;
import top.leafage.hypervisor.logging.repository.OperationLogRepository;
import top.leafage.hypervisor.logging.service.impl.OperationLogServiceImpl;
import top.leafage.common.logging.event.OperationLogEvent;

import java.util.HashMap;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;


/**
 * operation log service test
 *
 * @author wq li
 **/
@ExtendWith(MockitoExtension.class)
class OperationLogServiceImplTest {

    @Mock
    private OperationLogRepository operationLogRepository;

    @Mock
    private JdbcAggregateTemplate jdbcAggregateTemplate;

    @InjectMocks
    private OperationLogServiceImpl operationLogService;

    private OperationLog entity;

    @BeforeEach
    void setUp() {
        entity = new OperationLog();
        entity.setModule("test");
        entity.setResponse("body");
        entity.setParams(new HashMap<>());
        entity.setAction("test");
        entity.setStatus(OperationLogEvent.Status.SUCCEED);
    }

    @Test
    void retrieve() {
        Mockito.when(jdbcAggregateTemplate.findAll(ArgumentMatchers.any(Query.class), ArgumentMatchers.eq(OperationLog.class)))
                .thenReturn(List.of(entity));

        Mockito.when(jdbcAggregateTemplate.count(ArgumentMatchers.any(Query.class), ArgumentMatchers.eq(OperationLog.class)))
                .thenReturn(1L);

        Page<OperationLogVO> voPage = operationLogService.retrieve(0, 2, "id", true, "module:like:test");
        Assertions.assertEquals(1, voPage.getTotalElements());
        Assertions.assertEquals(1, voPage.getContent().size());
    }

    @Test
    void fetch() {
        Mockito.when(operationLogRepository.findById(ArgumentMatchers.anyLong())).thenReturn(Optional.of(entity));

        OperationLogVO vo = operationLogService.fetch(ArgumentMatchers.anyLong());
        Assertions.assertNotNull(vo);
        assertEquals("test", vo.module());
        Mockito.verify(operationLogRepository).findById(ArgumentMatchers.anyLong());
    }

    @Test
    void fetch_not_found() {
        Mockito.when(operationLogRepository.findById(ArgumentMatchers.anyLong())).thenReturn(Optional.empty());

        NoSuchElementException exception = Assertions.assertThrows(
                NoSuchElementException.class,
                () -> operationLogService.fetch(ArgumentMatchers.anyLong())
        );
        Assertions.assertEquals("operation log not found: 0", exception.getMessage());
        Mockito.verify(operationLogRepository).findById(ArgumentMatchers.anyLong());
    }

    @Test
    void remove() {
        Mockito.when(operationLogRepository.existsById(ArgumentMatchers.anyLong())).thenReturn(true);
        operationLogService.remove(1L);

        Mockito.verify(operationLogRepository).deleteById(ArgumentMatchers.anyLong());
    }

    @Test
    void remove_not_found() {
        Mockito.when(operationLogRepository.existsById(ArgumentMatchers.anyLong())).thenReturn(false);

        NoSuchElementException exception = Assertions.assertThrows(
                NoSuchElementException.class,
                () -> operationLogService.remove(ArgumentMatchers.anyLong())
        );
        Assertions.assertEquals("operation log not found: 0", exception.getMessage());
    }

    @Test
    void clear() {
        operationLogService.clear();

        Mockito.verify(operationLogRepository).deleteAll();
    }

}