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

package top.leafage.auth.messages.service.impl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;
import org.springframework.data.relational.core.query.Query;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import top.leafage.auth.messages.domain.Message;
import top.leafage.auth.messages.domain.MessageInbox;
import top.leafage.auth.messages.domain.vo.MessageInboxVO;
import top.leafage.auth.messages.repository.MessageInboxRepository;
import top.leafage.auth.messages.repository.MessageRepository;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.BDDMockito.when;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MessageInboxServiceImplTest {

    @Mock
    private MessageInboxRepository messageInboxRepository;

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private JdbcAggregateTemplate jdbcAggregateTemplate;

    @InjectMocks
    private MessageInboxServiceImpl messageInboxService;

    private Message message;

    private MessageInbox entity;

    @BeforeEach
    void setUp() {
        message = new Message("test", "body", "notice", Message.Scope.ALL);
        ReflectionTestUtils.setField(message, "id", 1L);
        entity = new MessageInbox(message.getId(), "test");
        ReflectionTestUtils.setField(entity, "id", 2L);
        SecurityContextHolder.getContext()
                .setAuthentication(new TestingAuthenticationToken("test", "password"));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void retrieve() {
        Mockito.when(jdbcAggregateTemplate.findAll(ArgumentMatchers.any(Query.class), ArgumentMatchers.eq(MessageInbox.class)))
                .thenReturn(List.of(entity));
        Mockito.when(jdbcAggregateTemplate.count(ArgumentMatchers.any(Query.class), ArgumentMatchers.eq(MessageInbox.class)))
                .thenReturn(1L);
        Mockito.when(messageRepository.findAllById(anyCollection())).thenReturn(List.of(message));

        Page<MessageInboxVO> voPage = messageInboxService.retrieve(0, 2, "id", true, "test");
        Assertions.assertEquals(1, voPage.getTotalElements());
        Assertions.assertEquals(1, voPage.getContent().size());
        Assertions.assertNotNull(voPage.getContent().getFirst().message());
        verify(messageRepository).findAllById(anyCollection());
    }

    @Test
    void remove() {
        when(messageInboxRepository.existsById(anyLong())).thenReturn(true);

        messageInboxService.remove(2L);
        verify(messageInboxRepository).deleteById(2L);
    }

    @Test
    void remove_not_found() {
        when(messageInboxRepository.existsById(anyLong())).thenReturn(false);

        NoSuchElementException exception = assertThrows(NoSuchElementException.class,
                () -> messageInboxService.remove(2L));
        assertEquals("message inbox not found: 2", exception.getMessage());
    }

    @Test
    void read() {
        when(messageInboxRepository.updateStatusAndReadAtById(2L)).thenReturn(1);

        assertTrue(messageInboxService.read(2L));
    }

    @Test
    void readAll() {
        when(messageInboxRepository.findAllByStatus(MessageInbox.Status.UNREAD)).thenReturn(List.of(entity));
        when(messageInboxRepository.updateStatusAndReadAtByIds(List.of(2L))).thenReturn(1);

        assertTrue(messageInboxService.readAll());
    }

    @Test
    void clear() {
        when(messageInboxRepository.findAllInbox()).thenReturn(List.of(entity));

        messageInboxService.clear();
        verify(messageInboxRepository).deleteAllById(List.of(2L));
    }
}