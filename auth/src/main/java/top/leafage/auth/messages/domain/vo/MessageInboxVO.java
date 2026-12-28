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

package top.leafage.auth.messages.domain.vo;

import top.leafage.auth.messages.domain.MessageInbox;

import java.time.Instant;

/**
 * vo class for message.
 *
 * @author wq li
 */
public record MessageInboxVO(
        Long id,
        MessageVO message,
        MessageInbox.Status status,
        Instant readAt
) {
    public static MessageInboxVO from(MessageInbox entity) {
        return MessageInboxVO.from(entity, null);
    }

    public static MessageInboxVO from(MessageInbox entity, MessageVO message) {
        return new MessageInboxVO(
                entity.getId(),
                message,
                entity.getStatus(),
                entity.getReadAt()
        );
    }
}