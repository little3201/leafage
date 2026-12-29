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

package top.leafage.auth.messages.repository;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import top.leafage.auth.messages.domain.MessageInbox;

import java.util.Collection;
import java.util.List;

/**
 * message inbox repository.
 *
 * @author wq li
 */
@Repository
public interface MessageInboxRepository extends CrudRepository<MessageInbox, Long> {

    /**
     * Find all.
     *
     * @return result.
     */
    @Query("SELECT * from message_inbox WHERE receiver = :#{principal?.name}")
    List<MessageInbox> findAllInbox();

    /**
     * Find all unread.
     *
     * @param status the status.
     * @return result.
     */
    @Query("SELECT * from message_inbox WHERE status = :status and receiver = :#{principal?.name}")
    List<MessageInbox> findAllByStatus(MessageInbox.Status status);

    /**
     * Read a record by pk.
     *
     * @param id The pk.
     * @return result.
     */
    @Modifying
    @Query("UPDATE message_inbox t SET status = 'READ', read_at = CURRENT_TIMESTAMP WHERE id = :id AND status = 'UNREAD' and receiver = :#{principal?.name}")
    int updateStatusAndReadAtById(Long id);

    /**
     * Read all.
     *
     * @param ids The pk.
     * @return result.
     */
    @Modifying
    @Query("UPDATE message_inbox t SET status = 'READ', read_at = CURRENT_TIMESTAMP WHERE id in (:ids) AND status = 'UNREAD' and receiver = :#{principal?.name}")
    int updateStatusAndReadAtByIds(Collection<Long> ids);

    /**
     * Remove by th pk of message.
     *
     * @param messageId the pk of message.
     */
    void deleteByMessageId(Long messageId);
}
