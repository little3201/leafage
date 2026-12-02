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

import jakarta.transaction.Transactional;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import top.leafage.common.logging.constants.LoggingConstant;
import top.leafage.common.logging.event.OperationLogEvent;

import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 * Temporary listener for operation logs.
 * <p>
 * The operation log table belongs to the business database, so the identity service
 * only writes to the application log for now. Replace this with an identity audit
 * table when the identity-side audit model is defined.
 *
 * @author wq li
 */
@Component
public class OperationLogListener {

    private final JdbcTemplate jdbcTemplate;

    public OperationLogListener(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Async
    @EventListener
    @Transactional
    public void handle(OperationLogEvent event) {
        jdbcTemplate.update(LoggingConstant.EXECUTE_SQL,
                event.getModule(), event.getAction(), event.getTargetId(), event.getParams(),
                event.getStatus(), event.getDuration(), event.getMessage(),
                Timestamp.valueOf(LocalDateTime.now()), event.getOperator());
    }

}
