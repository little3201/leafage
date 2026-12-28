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

package top.leafage.hypervisor.logging.domain;


import org.springframework.data.relational.core.mapping.Table;
import top.leafage.common.data.jdbc.domain.AbstractAuditable;

import java.net.InetAddress;
import java.util.Map;

/**
 * entity class for audit log.
 *
 * @author wq li
 */
@Table(name = "audit_logs")
public class AuditLog extends AbstractAuditable<String, Long> {

    private String module;

    private String action;

    private Long targetId;

    private Map<String, Object> oldValue;

    private Map<String, Object> newValue;

    private InetAddress ip;

    private Status status;

    private Long duration;


    public enum Status {
        SUCCEED,
        FAILED;

        public static Status of(String value) {
            return valueOf(value.toUpperCase());
        }
    }

    public String getModule() {
        return module;
    }

    public void setModule(String module) {
        this.module = module;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String operation) {
        this.action = operation;
    }

    public Long getTargetId() {
        return targetId;
    }

    public void setTargetId(Long objPk) {
        this.targetId = objPk;
    }

    public Map<String, Object> getOldValue() {
        return oldValue;
    }

    public void setOldValue(Map<String, Object> oldValue) {
        this.oldValue = oldValue;
    }

    public Map<String, Object> getNewValue() {
        return newValue;
    }

    public void setNewValue(Map<String, Object> newValue) {
        this.newValue = newValue;
    }

    public InetAddress getIp() {
        return ip;
    }

    public void setIp(InetAddress ip) {
        this.ip = ip;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public Long getDuration() {
        return duration;
    }

    public void setDuration(Long operatedTimes) {
        this.duration = operatedTimes;
    }
}
