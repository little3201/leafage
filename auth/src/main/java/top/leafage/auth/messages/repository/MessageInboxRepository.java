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

package top.leafage.auth.messages.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import top.leafage.auth.messages.domain.MessageInbox;

import java.util.Collection;
import java.util.List;

/**
 * message repository.
 *
 * @author wq li
 */
@Repository
public interface MessageInboxRepository extends JpaRepository<MessageInbox, Long>, JpaSpecificationExecutor<MessageInbox> {

    /**
     * Find all.
     *
     * @return result.
     */
    @Query("SELECT t from MessageInbox t WHERE t.receiver = ?#{ principal?.name }")
    List<MessageInbox> findAllInbox();

    /**
     * Find all unread.
     *
     * @param status the status.
     * @return result.
     */
    @Query("SELECT t from MessageInbox t WHERE t.status = :status and t.receiver = ?#{ principal?.name }")
    List<MessageInbox> findAllByStatus(MessageInbox.Status status);

    /**
     * Read a record by pk.
     *
     * @param id The pk.
     * @return result.
     */
    @Modifying
    @Query("UPDATE MessageInbox t SET t.status = 'READ', t.readAt = CURRENT_TIMESTAMP WHERE t.id = :id AND t.status = 'UNREAD' and t.receiver = ?#{ principal?.name }")
    int updateStatusAndReadAtById(Long id);

    /**
     * Read all.
     *
     * @param ids The pk.
     * @return result.
     */
    @Modifying
    @Query("UPDATE MessageInbox t SET t.status = 'READ', t.readAt = CURRENT_TIMESTAMP WHERE t.id in (:ids) AND t.status = 'UNREAD' and t.receiver = ?#{ principal?.name }")
    int updateStatusAndReadAtByIds(Collection<Long> ids);

    /**
     * Remove by th pk of message.
     *
     * @param messageId the pk of message.
     */
    void deleteByMessageId(Long messageId);
}
