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

package top.leafage.auth.messages.domain;

import org.springframework.data.relational.core.mapping.MappedCollection;
import org.springframework.data.relational.core.mapping.Table;
import top.leafage.common.data.jdbc.domain.AbstractAuditable;

import java.time.Instant;
import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * entity class for message.
 *
 * @author wq li
 */
@Table(name = "messages")
public class Message extends AbstractAuditable<String, Long> {

    private String title;

    private String body;

    private String type;

    private Scope scope;

    private Status status = Status.DRAFT;

    @MappedCollection(idColumn = "message_id")
    private Set<MessageTarget> targets = new HashSet<>();

    private Instant publishedAt;

    public Message() {
    }

    public Message(String title, String body, String type, Scope scope) {
        this.title = title;
        this.body = body;
        this.type = type;
        this.scope = scope;
    }

    public enum Scope {
        ALL,
        USER,
        GROUP,
        ROLE;
    }

    public enum Status {
        DRAFT,
        PUBLISHED,
        REVOKED;
    }

    public void addTarget(MessageTarget.TargetType type, Long targetId) {
        MessageTarget target = new MessageTarget(
                type,
                targetId
        );

        targets.add(target);
    }


    public void clearTargets() {
        targets.clear();
    }

    public void updateTargets(Scope scope, Collection<Long> targetIds) {
        clearTargets();
        if (scope == null || scope == Scope.ALL || targetIds == null) {
            return;
        }
        MessageTarget.TargetType type = MessageTarget.TargetType.valueOf(scope.name());
        targetIds.stream()
                .filter(Objects::nonNull)
                .distinct()
                .forEach(id -> addTarget(type, id));
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Scope getScope() {
        return scope;
    }

    public void setScope(Scope scope) {
        this.scope = scope;
    }

    public Set<MessageTarget> getTargets() {
        return targets;
    }

    public void setTargets(Set<MessageTarget> targets) {
        this.targets = targets;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }

    public void setPublishedAt(Instant publishedAt) {
        this.publishedAt = publishedAt;
    }
}
