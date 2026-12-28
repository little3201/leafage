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
import top.leafage.auth.identity.repository.GroupRepository;
import top.leafage.auth.identity.repository.RoleRepository;
import top.leafage.auth.identity.repository.UserRepository;
import top.leafage.auth.messages.domain.Message;
import top.leafage.auth.messages.domain.MessageTarget;
import top.leafage.auth.messages.domain.dto.MessageDTO;
import top.leafage.auth.messages.domain.vo.MessageVO;
import top.leafage.auth.messages.repository.MessageRepository;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;


/**
 * message service test
 *
 * @author wq li
 **/
@ExtendWith(MockitoExtension.class)
class MessageServiceImplTest {

    @Mock
    private MessageRepository messageRepository;

    @Mock
    private JdbcAggregateTemplate jdbcAggregateTemplate;

    @Mock
    private UserRepository userRepository;

    @Mock
    private GroupRepository groupRepository;

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private MessageServiceImpl messageService;

    private MessageDTO dto;
    private Message entity;

    @BeforeEach
    void setUp() {
        dto = new MessageDTO();
        dto.setTitle("test");
        dto.setBody("body");
        dto.setType("notice");
        dto.setScope(Message.Scope.ALL);

        entity = MessageDTO.toEntity(dto);
    }

    @Test
    void retrieve() {
        Mockito.when(jdbcAggregateTemplate.findAll(ArgumentMatchers.any(Query.class), ArgumentMatchers.eq(Message.class)))
                .thenReturn(List.of(entity));

        Mockito.when(jdbcAggregateTemplate.count(ArgumentMatchers.any(Query.class), ArgumentMatchers.eq(Message.class)))
                .thenReturn(1L);

        Page<MessageVO> voPage = messageService.retrieve(0, 2, "id", true, "test");
        Assertions.assertEquals(1, voPage.getTotalElements());
        Assertions.assertEquals(1, voPage.getContent().size());
    }

    @Test
    void retrieve_with_targets() {
        entity.addTarget(MessageTarget.TargetType.USER, 1L);
        Mockito.when(jdbcAggregateTemplate.findAll(ArgumentMatchers.any(Query.class), ArgumentMatchers.eq(Message.class)))
                .thenReturn(List.of(entity));

        Mockito.when(jdbcAggregateTemplate.count(ArgumentMatchers.any(Query.class), ArgumentMatchers.eq(Message.class)))
                .thenReturn(1L);

        Page<MessageVO> voPage = messageService.retrieve(0, 2, "id", true, null);
        Assertions.assertEquals(1, voPage.getContent().size());
        Assertions.assertEquals(1, voPage.getContent().getFirst().targets().size());
        Assertions.assertEquals(1L, voPage.getContent().getFirst().targets().getFirst().id());
        Mockito.verify(userRepository).findAllById(List.of(1L));
    }

    @Test
    void retrieve_empty() {
        Mockito.when(jdbcAggregateTemplate.findAll(ArgumentMatchers.any(Query.class), ArgumentMatchers.eq(Message.class)))
                .thenReturn(List.of());

        Mockito.when(jdbcAggregateTemplate.count(ArgumentMatchers.any(Query.class), ArgumentMatchers.eq(Message.class)))
                .thenReturn(0L);

        Page<MessageVO> voPage = messageService.retrieve(0, 2, "id", true, null);
        Assertions.assertEquals(0, voPage.getTotalElements());
        Assertions.assertTrue(voPage.getContent().isEmpty());
        Mockito.verifyNoInteractions(userRepository, groupRepository, roleRepository);
    }

    @Test
    void fetch() {
        Mockito.when(messageRepository.findById(ArgumentMatchers.anyLong())).thenReturn(Optional.of(entity));

        MessageVO vo = messageService.fetch(ArgumentMatchers.anyLong());
        Assertions.assertNotNull(vo);
        assertEquals("test", vo.title());
        Mockito.verify(messageRepository).findById(ArgumentMatchers.anyLong());
    }

    @Test
    void fetch_not_found() {
        Mockito.when(messageRepository.findById(ArgumentMatchers.anyLong())).thenReturn(Optional.empty());

        NoSuchElementException exception = Assertions.assertThrows(
                NoSuchElementException.class,
                () -> messageService.fetch(ArgumentMatchers.anyLong())
        );
        Assertions.assertEquals("message not found: 0", exception.getMessage());
        Mockito.verify(messageRepository).findById(ArgumentMatchers.anyLong());
    }

    @Test
    void create() {
        Mockito.when(messageRepository.existsByTitle("test")).thenReturn(false);
        Mockito.when(messageRepository.save(ArgumentMatchers.any(Message.class))).thenReturn(entity);

        MessageVO vo = messageService.create(dto);
        Assertions.assertNotNull(vo);
        assertEquals("test", vo.title());
        Mockito.verify(messageRepository).save(ArgumentMatchers.any(Message.class));
    }

    @Test
    void create_name_conflict() {
        Mockito.when(messageRepository.existsByTitle("test")).thenReturn(true);

        IllegalArgumentException exception = Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> messageService.create(dto)
        );
        Assertions.assertEquals("title already exists: test", exception.getMessage());
        Mockito.verify(messageRepository, Mockito.never()).save(ArgumentMatchers.any());
    }

    @Test
    void create_with_targets() {
        Mockito.when(messageRepository.existsByTitle("test")).thenReturn(false);
        Mockito.when(messageRepository.save(ArgumentMatchers.any(Message.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        dto.setScope(Message.Scope.USER);
        dto.setTargets(List.of(1L, 2L, 1L));
        MessageVO vo = messageService.create(dto);
        Assertions.assertEquals(2, vo.targets().size());
        Assertions.assertEquals(1L, vo.targets().get(0).id());
        Assertions.assertEquals(2L, vo.targets().get(1).id());
        Mockito.verify(userRepository).findAllById(List.of(1L, 2L));
    }

    @Test
    void create_scope_all_ignores_targets() {
        Mockito.when(messageRepository.existsByTitle("test")).thenReturn(false);
        Mockito.when(messageRepository.save(ArgumentMatchers.any(Message.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        dto.setScope(Message.Scope.ALL);
        dto.setTargets(List.of(1L));
        MessageVO vo = messageService.create(dto);
        Assertions.assertTrue(vo.targets().isEmpty());
        Mockito.verifyNoInteractions(userRepository, groupRepository, roleRepository);
    }

    @Test
    void create_targets_empty() {
        Mockito.when(messageRepository.existsByTitle("test")).thenReturn(false);

        dto.setScope(Message.Scope.GROUP);
        dto.setTargets(List.of());
        IllegalArgumentException exception = Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> messageService.create(dto)
        );
        Assertions.assertEquals("targets must not be empty for scope: GROUP", exception.getMessage());
        Mockito.verify(messageRepository, Mockito.never()).save(ArgumentMatchers.any());
    }

    @Test
    void modify() {
        Mockito.when(messageRepository.findById(ArgumentMatchers.anyLong())).thenReturn(Optional.of(entity));
        Mockito.when(messageRepository.existsByTitle("demo")).thenReturn(false);
        Mockito.when(messageRepository.save(ArgumentMatchers.any(Message.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        dto.setTitle("demo");
        MessageVO vo = messageService.modify(1L, dto);
        Assertions.assertNotNull(vo);
        assertEquals("demo", vo.title());
        Mockito.verify(messageRepository).save(ArgumentMatchers.any(Message.class));
    }

    @Test
    void modify_with_targets() {
        entity.addTarget(MessageTarget.TargetType.GROUP, 9L);
        Mockito.when(messageRepository.findById(ArgumentMatchers.anyLong())).thenReturn(Optional.of(entity));
        Mockito.when(messageRepository.existsByTitle("demo")).thenReturn(false);
        Mockito.when(messageRepository.save(ArgumentMatchers.any(Message.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        dto.setTitle("demo");
        dto.setScope(Message.Scope.USER);
        dto.setTargets(List.of(2L));
        MessageVO vo = messageService.modify(1L, dto);
        assertEquals("demo", vo.title());
        Assertions.assertEquals(1, vo.targets().size());
        Assertions.assertEquals(2L, vo.targets().getFirst().id());
        Mockito.verify(groupRepository, Mockito.never()).findAllById(ArgumentMatchers.any());
        Mockito.verify(userRepository).findAllById(List.of(2L));
    }

    @Test
    void modify_not_found() {
        Mockito.when(messageRepository.findById(ArgumentMatchers.anyLong())).thenReturn(Optional.empty());

        NoSuchElementException exception = Assertions.assertThrows(
                NoSuchElementException.class,
                () -> messageService.modify(1L, dto)
        );
        Assertions.assertEquals("message not found: 1", exception.getMessage());
    }

    @Test
    void modify_username_conflict() {
        Mockito.when(messageRepository.findById(ArgumentMatchers.anyLong())).thenReturn(Optional.of(entity));
        Mockito.when(messageRepository.existsByTitle("demo")).thenReturn(true);

        dto.setTitle("demo");
        IllegalArgumentException exception = Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> messageService.modify(1L, dto)
        );
        Assertions.assertEquals("title already exists: demo", exception.getMessage());
    }

    @Test
    void remove() {
        Mockito.when(messageRepository.existsById(ArgumentMatchers.anyLong())).thenReturn(true);
        messageService.remove(1L);

        Mockito.verify(messageRepository).deleteById(ArgumentMatchers.anyLong());
    }

    @Test
    void remove_not_found() {
        Mockito.when(messageRepository.existsById(ArgumentMatchers.anyLong())).thenReturn(false);

        NoSuchElementException exception = Assertions.assertThrows(
                NoSuchElementException.class,
                () -> messageService.remove(ArgumentMatchers.anyLong())
        );
        Assertions.assertEquals("message not found: 0", exception.getMessage());
    }
}