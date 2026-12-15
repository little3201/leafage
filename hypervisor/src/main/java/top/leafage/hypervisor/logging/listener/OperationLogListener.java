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

package top.leafage.hypervisor.logging.listener;

import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.json.JsonMapper;
import top.leafage.common.logging.constants.LoggingConstant;
import top.leafage.common.logging.event.OperationLogEvent;

import java.util.Map;

@Component
public class OperationLogListener {

    private final JdbcTemplate jdbcTemplate;
    private final JsonMapper jsonMapper;

    public OperationLogListener(JdbcTemplate jdbcTemplate, JsonMapper jsonMapper) {
        this.jdbcTemplate = jdbcTemplate;
        this.jsonMapper = jsonMapper;
    }

    @Async
    @EventListener
    public void handle(OperationLogEvent event) {
        jdbcTemplate.update(LoggingConstant.INSERT_SQL,
                event.getModule(),
                event.getAction(),
                event.getTargetId(),
                toJson(event.getParams()),
                event.getResponse(),
                event.getStatus() == null ? null : event.getStatus().name(),
                event.getDuration(),
                event.getMessage(),
                event.getOperatedBy());
    }

    private String toJson(Map<String, Object> params) {
        if (params == null) {
            return null;
        }
        return jsonMapper.writeValueAsString(params);
    }
}
