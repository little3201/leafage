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

package top.leafage.auth.platform.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;
import org.springframework.data.relational.core.query.Query;
import top.leafage.auth.identity.domain.Dictionary;
import top.leafage.auth.identity.domain.dto.DictionaryDTO;
import top.leafage.auth.identity.domain.vo.DictionaryVO;
import top.leafage.auth.identity.repository.DictionaryRepository;

import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.when;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/**
 * dictionary controller test
 *
 * @author wq li
 **/
@ExtendWith(MockitoExtension.class)
class DictionaryServiceImplTest {

    @Mock
    private DictionaryRepository dictionaryRepository;

    @Mock
    private JdbcAggregateTemplate jdbcAggregateTemplate;

    @InjectMocks
    private DictionaryServiceImpl dictionaryService;

    private DictionaryDTO dto;
    private Dictionary entity;

    @BeforeEach
    void setUp() {
        dto = new DictionaryDTO();
        dto.setName("test");
        dto.setSuperiorId(1L);

        entity = DictionaryDTO.toEntity(dto);
    }

    @Test
    void retrieve() {
        Mockito.when(jdbcAggregateTemplate.findAll(ArgumentMatchers.any(Query.class), ArgumentMatchers.eq(Dictionary.class)))
                .thenReturn(List.of(entity));

        Mockito.when(jdbcAggregateTemplate.count(ArgumentMatchers.any(Query.class), ArgumentMatchers.eq(Dictionary.class)))
                .thenReturn(1L);

        Page<DictionaryVO> voPage = dictionaryService.retrieve(0, 2, "id", true, "test");
        Assertions.assertEquals(1, voPage.getTotalElements());
        Assertions.assertEquals(1, voPage.getContent().size());
    }

    @Test
    void fetch() {
        Mockito.when(dictionaryRepository.findById(ArgumentMatchers.anyLong())).thenReturn(Optional.of(entity));

        DictionaryVO vo = dictionaryService.fetch(1L);
        Assertions.assertNotNull(vo);
        assertEquals("test", vo.name());
        Mockito.verify(dictionaryRepository).findById(ArgumentMatchers.anyLong());
    }

    @Test
    void fetch_not_found() {
        Mockito.when(dictionaryRepository.findById(ArgumentMatchers.anyLong())).thenReturn(Optional.empty());

        NoSuchElementException exception = Assertions.assertThrows(
                NoSuchElementException.class,
                () -> dictionaryService.fetch(ArgumentMatchers.anyLong())
        );
        Assertions.assertEquals("dictionary not found: 0", exception.getMessage());
        Mockito.verify(dictionaryRepository).findById(ArgumentMatchers.anyLong());
    }

    @Test
    void subset() {
        Mockito.when(dictionaryRepository.findAllBySuperiorId(ArgumentMatchers.anyLong())).thenReturn(List.of(entity));

        List<DictionaryVO> voList = dictionaryService.subset(1L);
        Assertions.assertEquals(1, voList.size());
    }

    @Test
    void subset_empty() {
        Mockito.when(dictionaryRepository.findAllBySuperiorId(ArgumentMatchers.anyLong())).thenReturn(Collections.emptyList());

        List<DictionaryVO> voList = dictionaryService.subset(1L);
        Assertions.assertEquals(Collections.emptyList(), voList);
    }

    @Test
    void create() {
        Mockito.when(dictionaryRepository.existsByName("test")).thenReturn(false);
        Mockito.when(dictionaryRepository.save(ArgumentMatchers.any(Dictionary.class))).thenReturn(entity);

        DictionaryVO vo = dictionaryService.create(dto);
        Assertions.assertNotNull(vo);
        assertEquals("test", vo.name());
        Mockito.verify(dictionaryRepository).save(ArgumentMatchers.any(Dictionary.class));
    }

    @Test
    void create_name_conflict() {
        Mockito.when(dictionaryRepository.existsByName("test")).thenReturn(true);

        IllegalArgumentException exception = Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> dictionaryService.create(dto)
        );
        Assertions.assertEquals("name already exists: test", exception.getMessage());
        Mockito.verify(dictionaryRepository, Mockito.never()).save(ArgumentMatchers.any());
    }

    @Test
    void modify() {
        Mockito.when(dictionaryRepository.findById(ArgumentMatchers.anyLong())).thenReturn(Optional.of(entity));
        Mockito.when(dictionaryRepository.existsByName("demo")).thenReturn(false);
        Mockito.when(dictionaryRepository.save(ArgumentMatchers.any(Dictionary.class))).thenReturn(entity);

        dto.setName("demo");
        DictionaryVO vo = dictionaryService.modify(1L, dto);
        Assertions.assertNotNull(vo);
        assertEquals("demo", vo.name());
        Mockito.verify(dictionaryRepository).save(ArgumentMatchers.any(Dictionary.class));
    }

    @Test
    void modify_username_conflict() {
        Mockito.when(dictionaryRepository.findById(ArgumentMatchers.anyLong())).thenReturn(Optional.of(entity));
        Mockito.when(dictionaryRepository.existsByName("demo")).thenReturn(true);

        dto.setName("demo");
        IllegalArgumentException exception = Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> dictionaryService.modify(1L, dto)
        );
        Assertions.assertEquals("name already exists: demo", exception.getMessage());
    }

    @Test
    void remove() {
        Mockito.when(dictionaryRepository.existsById(ArgumentMatchers.anyLong())).thenReturn(true);

        dictionaryService.remove(1L);
        Mockito.verify(dictionaryRepository).deleteById(ArgumentMatchers.anyLong());
    }

    @Test
    void remove_not_found() {
        Mockito.when(dictionaryRepository.existsById(ArgumentMatchers.anyLong())).thenReturn(false);

        NoSuchElementException exception = Assertions.assertThrows(
                NoSuchElementException.class,
                () -> dictionaryService.remove(ArgumentMatchers.anyLong())
        );
        Assertions.assertEquals("dictionary not found: 0", exception.getMessage());
    }

    @Test
    void enable() {
        Mockito.when(dictionaryRepository.existsById(ArgumentMatchers.anyLong())).thenReturn(true);
        Mockito.when(dictionaryRepository.updateEnabledById(ArgumentMatchers.anyLong())).thenReturn(1);

        boolean enabled = dictionaryService.enable(1L);
        Assertions.assertTrue(enabled);
    }

    @Test
    void enable_not_found() {
        Mockito.when(dictionaryRepository.existsById(ArgumentMatchers.anyLong())).thenReturn(false);

        NoSuchElementException exception = Assertions.assertThrows(
                NoSuchElementException.class,
                () -> dictionaryService.enable(1L)
        );
        Assertions.assertEquals("dictionary not found: 1", exception.getMessage());
    }
}