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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import top.leafage.auth.identity.domain.Group;
import top.leafage.auth.identity.domain.Role;
import top.leafage.auth.identity.domain.User;
import top.leafage.auth.identity.repository.GroupRepository;
import top.leafage.auth.identity.repository.RoleRepository;
import top.leafage.auth.identity.repository.UserRepository;
import top.leafage.auth.messages.domain.Message;
import top.leafage.auth.messages.domain.MessageTarget;
import top.leafage.auth.messages.domain.dto.MessageDTO;
import top.leafage.auth.messages.domain.vo.MessageVO;
import top.leafage.auth.messages.domain.vo.TargetVO;
import top.leafage.auth.messages.repository.MessageRepository;
import top.leafage.auth.messages.service.MessageService;
import top.leafage.common.logging.annotation.OperationLog;

import java.util.*;
import java.util.stream.Collectors;

import static org.springframework.data.relational.core.query.Query.query;
import static top.leafage.common.core.constants.GlobalConstant.ID_MUST_NOT_BE_NULL;

/**
 * message service impl.
 *
 * @author wq li
 */
@OperationLog("messages")
@Service
public class MessageServiceImpl implements MessageService {

    private final MessageRepository messageRepository;
    private final JdbcAggregateTemplate jdbcAggregateTemplate;

    private final UserRepository userRepository;
    private final GroupRepository groupRepository;
    private final RoleRepository roleRepository;

    /**
     * Constructor for MessageServiceImpl.
     *
     * @param messageRepository a {@link MessageRepository} object
     */
    public MessageServiceImpl(MessageRepository messageRepository, JdbcAggregateTemplate jdbcAggregateTemplate,
                              UserRepository userRepository, GroupRepository groupRepository, RoleRepository roleRepository) {
        this.messageRepository = messageRepository;
        this.jdbcAggregateTemplate = jdbcAggregateTemplate;
        this.userRepository = userRepository;
        this.groupRepository = groupRepository;
        this.roleRepository = roleRepository;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<MessageVO> retrieve(int page, int size, String sortBy, boolean descending, String filters) {
        Pageable pageable = pageable(page, size, sortBy, descending);
        Criteria criteria = buildCriteria(filters, Message.class);

        List<Message> messages = jdbcAggregateTemplate.findAll(query(criteria).with(pageable), Message.class);
        long total = jdbcAggregateTemplate.count(query(criteria), Message.class);
        if (messages.isEmpty()) {
            return new PageImpl<>(List.of(), pageable, total);
        }

        List<MessageTarget> targets = messages.stream()
                .flatMap(message -> message.getTargets().stream())
                .toList();

        Map<Long, String> users = resolveTargetUsers(targets);
        Map<Long, String> groups = resolveTargetGroups(targets);
        Map<Long, String> roles = resolveTargetRoles(targets);

        List<MessageVO> voList = messages.stream()
                .map(message -> MessageVO.from(message,
                        resolveTargets(message.getTargets(), users, groups, roles)))
                .toList();

        return new PageImpl<>(voList, pageable, total);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public MessageVO fetch(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);

        return messageRepository.findById(id)
                .map(MessageVO::from)
                .orElseThrow(() -> new NoSuchElementException("message not found: " + id));
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public MessageVO create(MessageDTO dto) {
        if (messageRepository.existsByTitle(dto.getTitle())) {
            throw new IllegalArgumentException("title already exists: " + dto.getTitle());
        }
        validateTargets(dto);
        Message entity = MessageDTO.toEntity(dto);
        entity.updateTargets(dto.getScope(), dto.getTargets());
        entity = messageRepository.save(entity);
        return toVO(entity);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public MessageVO modify(Long id, MessageDTO dto) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);
        Message existing = messageRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("message not found: " + id));
        if (!existing.getTitle().equals(dto.getTitle()) &&
                messageRepository.existsByTitle(dto.getTitle())) {
            throw new IllegalArgumentException("title already exists: " + dto.getTitle());
        }
        validateTargets(dto);
        existing.setTitle(dto.getTitle());
        existing.setBody(dto.getBody());
        existing.setType(dto.getType());
        existing.setScope(dto.getScope());
        existing.updateTargets(dto.getScope(), dto.getTargets());
        Message entity = messageRepository.save(existing);
        return toVO(entity);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public void remove(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);
        if (!messageRepository.existsById(id)) {
            throw new NoSuchElementException("message not found: " + id);
        }
        messageRepository.deleteById(id);
    }


    private void validateTargets(MessageDTO dto) {
        if (dto.getScope() != Message.Scope.ALL &&
                (dto.getTargets() == null || dto.getTargets().isEmpty())) {
            throw new IllegalArgumentException("targets must not be empty for scope: " + dto.getScope());
        }
    }

    private MessageVO toVO(Message message) {
        List<MessageTarget> targets = List.copyOf(message.getTargets());
        return MessageVO.from(message, resolveTargets(targets,
                resolveTargetUsers(targets), resolveTargetGroups(targets), resolveTargetRoles(targets)));
    }

    private List<TargetVO> resolveTargets(Collection<MessageTarget> targets, Map<Long, String> userNames,
                                          Map<Long, String> groupNames, Map<Long, String> roleNames) {
        return targets.stream()
                .sorted(Comparator.comparing(MessageTarget::getType)
                        .thenComparing(MessageTarget::getTargetId))
                .map(target -> {
                    String name = switch (target.getType()) {
                        case USER -> userNames.get(target.getTargetId());
                        case GROUP -> groupNames.get(target.getTargetId());
                        case ROLE -> roleNames.get(target.getTargetId());
                    };

                    return TargetVO.from(target, name);
                })
                .toList();
    }

    private Map<Long, String> resolveTargetUsers(List<MessageTarget> targets) {
        List<Long> ids = targets.stream()
                .filter(t -> t.getType() == MessageTarget.TargetType.USER)
                .map(MessageTarget::getTargetId)
                .distinct()
                .toList();
        if (ids.isEmpty()) {
            return Map.of();
        }

        return userRepository.findAllById(ids)
                .stream()
                .collect(Collectors.toMap(User::getId, User::getFullName));
    }

    private Map<Long, String> resolveTargetGroups(List<MessageTarget> targets) {
        List<Long> ids = targets.stream()
                .filter(t -> t.getType() == MessageTarget.TargetType.GROUP)
                .map(MessageTarget::getTargetId)
                .distinct()
                .toList();
        if (ids.isEmpty()) {
            return Map.of();
        }

        return groupRepository.findAllById(ids)
                .stream()
                .collect(Collectors.toMap(Group::getId, Group::getName));
    }

    private Map<Long, String> resolveTargetRoles(List<MessageTarget> targets) {
        List<Long> ids = targets.stream()
                .filter(t -> t.getType() == MessageTarget.TargetType.ROLE)
                .map(MessageTarget::getTargetId)
                .distinct()
                .toList();
        if (ids.isEmpty()) {
            return Map.of();
        }

        return roleRepository.findAllById(ids)
                .stream()
                .collect(Collectors.toMap(Role::getId, Role::getName));
    }
}
