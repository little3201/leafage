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

package top.leafage.hypervisor.logging.domain.vo;


import top.leafage.hypervisor.logging.domain.SchedulerLog;

import java.time.Instant;

/**
 * vo class for scheduler_logs.
 *
 * @author wq li
 */
public record SchedulerLogVO(
        Long id,
        String name,
        Instant startTime,
        Long duration,
        String status,
        Instant nextExecuteTime,
        String record
) {
    public static SchedulerLogVO from(SchedulerLog entity) {
        return new SchedulerLogVO(
                entity.getId(),
                entity.getName(),
                entity.getStartTime(),
                entity.getDuration(),
                entity.getStatus().name(),
                entity.getNextExecuteTime(),
                entity.getRecord()
        );
    }
}
