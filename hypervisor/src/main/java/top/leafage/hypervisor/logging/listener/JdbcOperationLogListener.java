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
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import top.leafage.common.logging.event.OperationLogEvent;
import top.leafage.hypervisor.logging.domain.OperationLog;
import top.leafage.hypervisor.logging.repository.OperationLogRepository;

/**
 * Operation log configuration
 */
@Component
public class JdbcOperationLogListener {

    private final OperationLogRepository operationLogRepository;

    public JdbcOperationLogListener(OperationLogRepository operationLogRepository) {
        this.operationLogRepository = operationLogRepository;
    }

    @Async
    @EventListener
    public void handle(OperationLogEvent event) {
        OperationLog operationLog = new OperationLog(
                event.getModule(),
                event.getAction(),
                event.getTargetId(),
                event.getParams(),
                event.getResponse(),
                event.getStatus(),
                event.getDuration(),
                event.getMessage(),
                event.getOperatedBy(),
                event.getOperatedAt());
        operationLogRepository.save(operationLog);
    }

}
