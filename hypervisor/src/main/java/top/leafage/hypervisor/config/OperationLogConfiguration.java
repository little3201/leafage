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

package top.leafage.hypervisor.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import tools.jackson.databind.json.JsonMapper;
import top.leafage.common.logging.constants.LoggingConstant;
import top.leafage.common.logging.event.OperationLogEvent;

import java.sql.Timestamp;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Operation log configuration
 */
@Configuration
public class OperationLogConfiguration {

    @Bean
    public Consumer<OperationLogEvent> operationLogHandler(
            JdbcTemplate jdbcTemplate,
            JsonMapper jsonMapper) {

        return event -> {
            jdbcTemplate.update(
                    LoggingConstant.INSERT_SQL,
                    event.getModule(),
                    event.getAction(),
                    event.getTargetId(),
                    toJson(event.getParams(), jsonMapper),
                    event.getResponse(),
                    event.getStatus() == null
                            ? null : event.getStatus().name(),
                    event.getDuration(),
                    event.getMessage(),
                    event.getOperatedBy(),
                    Timestamp.from(event.getOperatedAt())
            );
        };
    }

    private String toJson(Map<String, Object> params, JsonMapper jsonMapper) {
        if (params == null) {
            return null;
        }
        return jsonMapper.writeValueAsString(params);
    }
}
