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

package top.leafage.auth.identity.listener;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import top.leafage.common.logging.event.OperationLogEvent;

import java.util.Map;

/**
 * Persists operation logs emitted by the identity and message services.
 *
 * @author wq li
 */
@Component
public class OperationLogListener {

    private static final String INSERT_SQL = """
            INSERT INTO operation_logs
                (id, module, action, target_id, params, response, status, duration, message, created_by, created_date)
            VALUES
                (nextval('operation_logs_seq'), ?, ?, ?, CAST(? AS jsonb), ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
            """;

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper;

    public OperationLogListener(JdbcTemplate jdbcTemplate, ObjectMapper objectMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.objectMapper = objectMapper;
    }

    @Async
    @EventListener
    @Transactional
    public void handle(OperationLogEvent event) {
        jdbcTemplate.update(INSERT_SQL,
                event.getModule(),
                event.getAction(),
                event.getTargetId(),
                toJson(event.getParams()),
                event.getResponse(),
                event.getStatus() == null ? null : event.getStatus().name(),
                event.getDuration(),
                event.getMessage(),
                event.getOperator());
    }

    private String toJson(Map<String, Object> params) {
        if (params == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(params);
        } catch (JsonProcessingException ex) {
            return null;
        }
    }

}
