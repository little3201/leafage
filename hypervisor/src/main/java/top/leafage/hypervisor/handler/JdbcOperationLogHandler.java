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

package top.leafage.hypervisor.handler;

import org.postgresql.util.PGobject;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import top.leafage.common.logging.constants.LoggingConstant;
import top.leafage.common.logging.event.OperationLogEvent;
import top.leafage.common.logging.handler.OperationLogHandler;

import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Map;

/**
 * Operation log configuration
 */
@Component
public class JdbcOperationLogHandler implements OperationLogHandler {

    private final JdbcTemplate jdbcTemplate;
    private final JsonMapper jsonMapper;

    public JdbcOperationLogHandler(JdbcTemplate jdbcTemplate, JsonMapper jsonMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void handle(OperationLogEvent event) {
        jdbcTemplate.update(
                LoggingConstant.INSERT_SQL,
                event.getModule(),
                event.getAction(),
                event.getTargetId(),
                toJsonb(event.getParams()),
                event.getResponse(),
                event.getStatus() == null
                        ? null : event.getStatus().name(),
                event.getDuration(),
                event.getMessage(),
                event.getOperatedBy(),
                Timestamp.from(event.getOperatedAt()));
    }

    private PGobject toJsonb(Map<String, Object> params) {
        if (params == null) {
            return null;
        }

        try {
            PGobject jsonb = new PGobject();
            jsonb.setType("jsonb");
            jsonb.setValue(jsonMapper.writeValueAsString(params));
            return jsonb;
        } catch (JacksonException | SQLException e) {
            throw new IllegalStateException("Operation logs params serialization error: ", e);
        }
    }

}
