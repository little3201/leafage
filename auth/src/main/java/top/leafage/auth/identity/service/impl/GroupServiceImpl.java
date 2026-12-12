/*
 *
 *  * Copyright(c) 2019-present the original author or authors.
 *  *
 *  * Licensed under the Apache License, Version 2.0 (the "License");
 *  * you may not use this file except in compliance with the License.
 *  * You may obtain a copy of the License at
 *  *       https://www.apache.org/licenses/LICENSE-2.0
 *  *
 *  * Unless required by applicable law or agreed to in writing, software
 *  * distributed under the License is distributed on an "AS IS" BASIS,
 *  * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  * See the License for the specific language governing permissions and
 *  * limitations under the License.
 *
 */
package top.leafage.auth.identity.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import top.leafage.auth.identity.domain.Group;
import top.leafage.auth.identity.domain.dto.GroupDTO;
import top.leafage.auth.identity.domain.vo.GroupVO;
import top.leafage.auth.identity.repository.GroupRepository;
import top.leafage.auth.identity.service.GroupService;
import top.leafage.common.data.core.domain.TreeNode;

import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;

import static org.springframework.data.relational.core.query.Query.query;
import static top.leafage.common.core.constants.GlobalConstant.ID_MUST_NOT_BE_NULL;
import static top.leafage.common.data.core.converter.AbstractTreeNodeConverter.buildTree;


/**
 * group service impl.
 *
 * @author wq li
 */
@Service
public class GroupServiceImpl implements GroupService {

    private final GroupRepository groupRepository;
    private final JdbcAggregateTemplate jdbcAggregateTemplate;

    /**
     * Constructor for GroupServiceImpl.
     *
     * @param groupRepository a {@link GroupRepository} object
     */
    public GroupServiceImpl(GroupRepository groupRepository, JdbcAggregateTemplate jdbcAggregateTemplate) {
        this.groupRepository = groupRepository;
        this.jdbcAggregateTemplate = jdbcAggregateTemplate;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<GroupVO> retrieve(int page, int size, String sortBy, boolean descending, String filters) {
        Pageable pageable = pageable(page, size, sortBy, descending);
        Criteria criteria = buildCriteria(filters, Group.class);
        if (!StringUtils.hasText(filters) || !filters.contains("superiorId")) {
            criteria = criteria.and("superior_id").isNull();
        }

        List<GroupVO> voList = jdbcAggregateTemplate.findAll(query(criteria).with(pageable), Group.class)
                .stream().map(GroupVO::from)
                .toList();
        return new PageImpl<>(voList, pageable, jdbcAggregateTemplate.count(query(criteria), Group.class));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<TreeNode<Long>> tree() {
        List<Group> groups = groupRepository.findAll();
        if (CollectionUtils.isEmpty(groups)) {
            return Collections.emptyList();
        }
        List<TreeNode<Long>> nodes = groups.stream()
                .map(group -> TreeNode.<Long>withId(group.getId())
                        .name(group.getName())
                        .superiorId(group.getSuperiorId() == null ? null : group.getSuperiorId().getId())
                        .build())
                .toList();
        return buildTree(nodes);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public GroupVO fetch(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);

        return groupRepository.findById(id)
                .map(GroupVO::from)
                .orElseThrow(() -> new NoSuchElementException("group not found: " + id));
    }

    @Transactional
    @Override
    public boolean enable(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);
        if (!groupRepository.existsById(id)) {
            throw new NoSuchElementException("group not found: " + id);
        }
        return groupRepository.updateEnabledById(id) > 0;
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public GroupVO create(GroupDTO dto) {
        if (groupRepository.existsByName(dto.getName())) {
            throw new IllegalArgumentException("name already exists: " + dto.getName());
        }
        Group entity = groupRepository.save(GroupDTO.toEntity(dto));
        return GroupVO.from(entity);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public GroupVO modify(Long id, GroupDTO dto) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);

        Group existing = groupRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("group not found: " + id));
        if (!existing.getName().equals(dto.getName()) &&
                groupRepository.existsByName(dto.getName())) {
            throw new IllegalArgumentException("name already exists: " + dto.getName());
        }

        dto.applyTo(existing);
        Group entity = groupRepository.save(existing);
        return GroupVO.from(entity);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public void remove(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);
        if (!groupRepository.existsById(id)) {
            throw new NoSuchElementException("group not found: " + id);
        }
        groupRepository.deleteById(id);
    }

}
