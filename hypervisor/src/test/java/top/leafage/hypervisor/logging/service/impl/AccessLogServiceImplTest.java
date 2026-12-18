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
import top.leafage.hypervisor.logging.domain.AccessLog;
import top.leafage.hypervisor.logging.domain.vo.AccessLogVO;
import top.leafage.hypervisor.logging.repository.AccessLogRepository;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * access log service test
 *
 * @author wq li
 **/
@ExtendWith(MockitoExtension.class)
class AccessLogServiceImplTest {

    @Mock
    private AccessLogRepository accessLogRepository;

    @Mock
    private JdbcAggregateTemplate jdbcAggregateTemplate;

    @InjectMocks
    private AccessLogServiceImpl accessLogService;

    private AccessLog entity;

    @BeforeEach
    void setUp() {
        entity = new AccessLog();
        entity.setUrl("test");
        entity.setHttpMethod("test");
        entity.setParams("test");
        entity.setBody(Map.of("name", "test"));
    }

    @Test
    void retrieve() {
        Mockito.when(jdbcAggregateTemplate.findAll(ArgumentMatchers.any(Query.class), ArgumentMatchers.eq(AccessLog.class)))
                .thenReturn(List.of(entity));

        Mockito.when(jdbcAggregateTemplate.count(ArgumentMatchers.any(Query.class), ArgumentMatchers.eq(AccessLog.class)))
                .thenReturn(1L);

        Page<AccessLogVO> voPage = accessLogService.retrieve(0, 2, "id", true, "test");
        Assertions.assertEquals(1, voPage.getTotalElements());
        Assertions.assertEquals(1, voPage.getContent().size());
    }

    @Test
    void fetch() {
        Mockito.when(accessLogRepository.findById(ArgumentMatchers.anyLong())).thenReturn(Optional.of(entity));

        AccessLogVO vo = accessLogService.fetch(ArgumentMatchers.anyLong());
        Assertions.assertNotNull(vo);
        assertEquals("test", vo.url());
        assertEquals(Map.of("name", "test"), vo.body());
        Mockito.verify(accessLogRepository).findById(ArgumentMatchers.anyLong());
    }

    @Test
    void fetch_not_found() {
        Mockito.when(accessLogRepository.findById(ArgumentMatchers.anyLong())).thenReturn(Optional.empty());

        NoSuchElementException exception = Assertions.assertThrows(
                NoSuchElementException.class,
                () -> accessLogService.fetch(ArgumentMatchers.anyLong())
        );
        Assertions.assertEquals("access log not found: 0", exception.getMessage());
        Mockito.verify(accessLogRepository).findById(ArgumentMatchers.anyLong());
    }

    @Test
    void remove() {
        Mockito.when(accessLogRepository.existsById(ArgumentMatchers.anyLong())).thenReturn(true);
        accessLogService.remove(1L);

        Mockito.verify(accessLogRepository).deleteById(ArgumentMatchers.anyLong());
    }

    @Test
    void remove_not_found() {
        Mockito.when(accessLogRepository.existsById(ArgumentMatchers.anyLong())).thenReturn(false);

        NoSuchElementException exception = Assertions.assertThrows(
                NoSuchElementException.class,
                () -> accessLogService.remove(ArgumentMatchers.anyLong())
        );
        Assertions.assertEquals("access log not found: 0", exception.getMessage());
    }

    @Test
    void clear() {
        accessLogService.clear();

        Mockito.verify(accessLogRepository).deleteAll();
    }

}