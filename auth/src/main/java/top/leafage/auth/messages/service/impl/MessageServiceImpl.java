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

import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.StringUtils;
import top.leafage.auth.identity.domain.Group;
import top.leafage.auth.identity.domain.Role;
import top.leafage.auth.identity.domain.User;
import top.leafage.auth.identity.repository.GroupRepository;
import top.leafage.auth.identity.repository.RoleRepository;
import top.leafage.auth.identity.repository.UserRepository;
import top.leafage.auth.messages.domain.Message;
import top.leafage.auth.messages.domain.MessageInbox;
import top.leafage.auth.messages.domain.MessageTarget;
import top.leafage.auth.messages.domain.dto.MessageDTO;
import top.leafage.auth.messages.domain.vo.MessageVO;
import top.leafage.auth.messages.domain.vo.TargetVO;
import top.leafage.auth.messages.repository.MessageInboxRepository;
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
    private final MessageInboxRepository messageInboxRepository;
    private final JdbcAggregateTemplate jdbcAggregateTemplate;

    private final UserRepository userRepository;
    private final GroupRepository groupRepository;
    private final RoleRepository roleRepository;

    /**
     * Constructor for MessageServiceImpl.
     *
     * @param messageRepository a {@link MessageRepository} object
     */
    public MessageServiceImpl(MessageRepository messageRepository, MessageInboxRepository messageInboxRepository, JdbcAggregateTemplate jdbcAggregateTemplate,
                              UserRepository userRepository, GroupRepository groupRepository, RoleRepository roleRepository) {
        this.messageRepository = messageRepository;
        this.messageInboxRepository = messageInboxRepository;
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

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public boolean publish(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);

        Message message = messageRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("message not found: " + id));
        if (message.getStatus() != Message.Status.DRAFT) {
            throw new IllegalStateException("message status is not draft, can not be published.");
        }

        int published = messageRepository.updateStatusAndPublishedAtById(id, Message.Status.PUBLISHED);
        if (published > 0) {
            List<User> receivers = resolveReceivers(message);
            List<MessageInbox> inboxList = receivers.stream()
                    .map(receiver -> new MessageInbox(message.getId(), receiver.getUsername()))
                    .toList();
            messageInboxRepository.saveAll(inboxList);
        }

        return published > 0;
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public boolean revoke(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);

        int revoked = messageRepository.updateStatusAndPublishedAtNullById(id, Message.Status.REVOKED);
        if (revoked > 0) {
            messageInboxRepository.deleteByMessageId(id);
        }

        return revoked > 0;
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

    private List<User> resolveReceivers(Message message) {
        return switch (message.getScope()) {
            case ALL -> userRepository.findAll(Example.of(new User()));
            case USER -> resolveUsers(message);
            case GROUP -> resolveGroups(message);
            case ROLE -> resolveRoles(message);
        };
    }

    private List<User> resolveUsers(Message message) {
        List<Long> ids = message.getTargets().stream()
                .filter(target -> target.getType() == MessageTarget.TargetType.USER)
                .map(MessageTarget::getTargetId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (ids.isEmpty()) {
            return List.of();
        }

        return userRepository.findAllById(ids);
    }

    private List<User> resolveGroups(Message message) {
        List<Long> groupIds = message.getTargets().stream()
                .filter(target -> target.getType() == MessageTarget.TargetType.GROUP)
                .map(MessageTarget::getTargetId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (groupIds.isEmpty()) {
            return List.of();
        }

        List<String> usernames = groupRepository.findWithMembersByIdIn(groupIds).stream()
                .map(Group::getMembers)
                .filter(Objects::nonNull)
                .flatMap(Collection::stream)
                .map(member -> member.getUsername())
                .filter(StringUtils::hasText)
                .distinct()
                .toList();
        if (usernames.isEmpty()) {
            return List.of();
        }

        return userRepository.findAllByUsernameIn(usernames);
    }

    private List<User> resolveRoles(Message message) {
        List<Long> roleIds = message.getTargets().stream()
                .filter(target -> target.getType() == MessageTarget.TargetType.ROLE)
                .map(MessageTarget::getTargetId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (roleIds.isEmpty()) {
            return List.of();
        }

        return userRepository.findByRolesIdIn(roleIds);
    }
}
