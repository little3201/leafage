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

package top.leafage.auth.messages.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import top.leafage.auth.messages.domain.Message;
import top.leafage.auth.messages.domain.MessageInbox;
import top.leafage.auth.messages.domain.vo.MessageInboxVO;
import top.leafage.auth.messages.domain.vo.MessageVO;
import top.leafage.auth.messages.repository.MessageInboxRepository;
import top.leafage.auth.messages.repository.MessageRepository;
import top.leafage.auth.messages.service.MessageInboxService;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static org.springframework.data.relational.core.query.Query.query;
import static top.leafage.common.core.constants.GlobalConstant.ID_MUST_NOT_BE_NULL;
import static top.leafage.common.core.constants.GlobalConstant._MUST_NOT_BE_NULL;

@Service
public class MessageInboxServiceImpl implements MessageInboxService {

    private final MessageInboxRepository messageInboxRepository;
    private final MessageRepository messageRepository;
    private final JdbcAggregateTemplate jdbcAggregateTemplate;

    /**
     * Constructor for MessageServiceImpl.
     *
     * @param messageInboxRepository a {@link MessageInboxRepository} object
     */
    public MessageInboxServiceImpl(MessageInboxRepository messageInboxRepository, MessageRepository messageRepository, JdbcAggregateTemplate jdbcAggregateTemplate) {
        this.messageInboxRepository = messageInboxRepository;
        this.messageRepository = messageRepository;
        this.jdbcAggregateTemplate = jdbcAggregateTemplate;
    }

    /**
     * {@inheritDoc}
     */
    @Transactional(readOnly = true)
    @Override
    public Page<MessageInboxVO> retrieve(int page, int size, String sortBy, boolean descending, String filters) {
        Pageable pageable = pageable(page, size, sortBy, descending);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Assert.notNull(authentication, String.format(_MUST_NOT_BE_NULL, "authentication"));

        Criteria criteria = buildCriteria(filters, MessageInbox.class)
                .and("receiver").is(authentication.getName());

        List<MessageInbox> inboxList = jdbcAggregateTemplate.findAll(
                query(criteria).with(pageable),
                MessageInbox.class
        );

        Set<Long> messageIds = inboxList.stream().map(MessageInbox::getMessageId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<Long, Message> messageMap = messageIds.isEmpty()
                ? Map.of()
                : messageRepository.findAllById(messageIds).stream()
                .collect(Collectors.toMap(Message::getId, Function.identity()));

        List<MessageInboxVO> voList = inboxList.stream()
                .map(inbox -> MessageInboxVO.from(
                        inbox,
                        Optional.ofNullable(messageMap.get(inbox.getMessageId()))
                                .map(MessageVO::from)
                                .orElse(null)
                ))
                .toList();

        return new PageImpl<>(voList, pageable, jdbcAggregateTemplate.count(query(criteria), MessageInbox.class));
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public void remove(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);
        if (!messageInboxRepository.existsById(id)) {
            throw new NoSuchElementException("message inbox not found: " + id);
        }
        messageInboxRepository.deleteById(id);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public boolean read(Long id) {
        return messageInboxRepository.updateStatusAndReadAtById(id) > 0;
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public boolean readAll() {
        List<Long> ids = messageInboxRepository.findAllByStatus(MessageInbox.Status.UNREAD)
                .stream().map(MessageInbox::getId)
                .toList();
        return messageInboxRepository.updateStatusAndReadAtByIds(ids) > 0;
    }

    @Override
    public void clear() {
        List<Long> ids = messageInboxRepository.findAllInbox()
                .stream().map(MessageInbox::getId)
                .toList();
        messageInboxRepository.deleteAllById(ids);
    }


}
