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

package top.leafage.hypervisor.platform.service.impl;

import org.springframework.cglib.beans.BeanCopier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;
import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.data.relational.core.query.Criteria;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import top.leafage.common.logging.annotation.OperationLog;
import top.leafage.hypervisor.platform.domain.Dictionary;
import top.leafage.hypervisor.platform.domain.dto.DictionaryDTO;
import top.leafage.hypervisor.platform.domain.vo.DictionaryVO;
import top.leafage.hypervisor.platform.repository.DictionaryRepository;
import top.leafage.hypervisor.platform.service.DictionaryService;

import java.util.*;
import java.util.stream.Collectors;

import static org.springframework.data.relational.core.query.Query.query;
import static top.leafage.common.core.constants.GlobalConstant.ID_MUST_NOT_BE_NULL;

/**
 * dictionary service impl.
 *
 * @author wq li
 */
@OperationLog("dictionaries")
@Service
public class DictionaryServiceImpl implements DictionaryService {

    private static final BeanCopier copier = BeanCopier.create(DictionaryDTO.class, Dictionary.class, false);
    private final DictionaryRepository dictionaryRepository;
    private final JdbcAggregateTemplate jdbcAggregateTemplate;

    /**
     * Constructor for DictionaryServiceImpl.
     *
     * @param dictionaryRepository a {@link DictionaryRepository} object
     */
    public DictionaryServiceImpl(DictionaryRepository dictionaryRepository, JdbcAggregateTemplate jdbcAggregateTemplate) {
        this.dictionaryRepository = dictionaryRepository;
        this.jdbcAggregateTemplate = jdbcAggregateTemplate;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Page<DictionaryVO> retrieve(int page, int size, String sortBy, boolean descending, String filters) {
        Pageable pageable = pageable(page, size, sortBy, descending);
        Criteria criteria = buildCriteria(filters, Dictionary.class);
        if (!StringUtils.hasText(filters) || !filters.contains("superiorId")) {
            criteria = criteria.and("superior_id").isNull();
        }

        List<Dictionary> dictionaries = jdbcAggregateTemplate.findAll(
                query(criteria).with(pageable),
                Dictionary.class
        );
        long total = jdbcAggregateTemplate.count(query(criteria), Dictionary.class);
        if (CollectionUtils.isEmpty(dictionaries)) {
            return new PageImpl<>(Collections.emptyList(), pageable, total);
        }

        Set<Long> ids = dictionaries.stream()
                .map(Dictionary::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        Map<Long, Long> countMap = dictionaryRepository.countBySuperiorIdsGrouped(ids).stream()
                .collect(Collectors.toMap(
                        row -> (Long) row[0],  // superiorId
                        row -> (Long) row[1]   // count
                ));

        List<DictionaryVO> voList = dictionaries.stream()
                .map(entity -> DictionaryVO.from(
                        entity,
                        countMap.getOrDefault(entity.getId(), 0L)
                ))
                .toList();
        return new PageImpl<>(voList, pageable, total);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public DictionaryVO fetch(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);

        return dictionaryRepository.findById(id)
                .map(DictionaryVO::from)
                .orElseThrow(() -> new NoSuchElementException("dictionary not found: " + id));
    }

    @Transactional
    @Override
    public boolean enable(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);
        if (!dictionaryRepository.existsById(id)) {
            throw new NoSuchElementException("dictionary not found: " + id);
        }
        return dictionaryRepository.updateEnabledById(id, Boolean.TRUE) > 0;
    }

    @Transactional
    @Override
    public boolean disable(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);
        if (!dictionaryRepository.existsById(id)) {
            throw new NoSuchElementException("dictionary not found: " + id);
        }
        return dictionaryRepository.updateEnabledById(id, Boolean.FALSE) > 0;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<DictionaryVO> subset(Long id) {
        List<Dictionary> dictionaries;
        if (id == null) {
            dictionaries = dictionaryRepository.findAllBySuperiorIdIsNull();
        } else {
            dictionaries = dictionaryRepository.findAllBySuperiorId(AggregateReference.to(id));
        }
        if (CollectionUtils.isEmpty(dictionaries)) {
            return Collections.emptyList();
        }

        Set<Long> ids = dictionaries.stream()
                .map(Dictionary::getId)
                .collect(Collectors.toSet());

        List<Object[]> countResults = dictionaryRepository.countBySuperiorIdsGrouped(ids);
        Map<Long, Long> countMap = countResults.stream()
                .collect(Collectors.toMap(
                        row -> (Long) row[0],  // superiorId
                        row -> (Long) row[1]   // count
                ));

        return dictionaries.stream()
                .map(entity -> {
                    long count = countMap.getOrDefault(entity.getId(), 0L);
                    return DictionaryVO.from(entity, count);
                })
                .toList();
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public DictionaryVO create(DictionaryDTO dto) {
        if (dictionaryRepository.existsByName(dto.getName())) {
            throw new IllegalArgumentException("name already exists: " + dto.getName());
        }
        Dictionary entity = dictionaryRepository.save(DictionaryDTO.toEntity(dto));
        return DictionaryVO.from(entity);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public DictionaryVO modify(Long id, DictionaryDTO dto) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);

        Dictionary existing = dictionaryRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("dictionary not found: " + id));
        if (!existing.getName().equals(dto.getName()) &&
                dictionaryRepository.existsByName(dto.getName())) {
            throw new IllegalArgumentException("name already exists: " + dto.getName());
        }

        copier.copy(dto, existing, null);
        Dictionary entity = dictionaryRepository.save(existing);
        return DictionaryVO.from(entity);
    }

    /**
     * {@inheritDoc}
     */
    @Transactional
    @Override
    public void remove(Long id) {
        Assert.notNull(id, ID_MUST_NOT_BE_NULL);
        if (!dictionaryRepository.existsById(id)) {
            throw new NoSuchElementException("dictionary not found: " + id);
        }
        dictionaryRepository.deleteById(id);
    }

}
