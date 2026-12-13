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

package top.leafage.hypervisor.platform.repository;


import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import top.leafage.hypervisor.config.mapper.SuperiorCountRowMapper;
import top.leafage.hypervisor.platform.domain.Dictionary;

import java.util.Collection;
import java.util.List;

/**
 * dictionary repository.
 *
 * @author wq li
 */
@Repository
public interface DictionaryRepository extends CrudRepository<Dictionary, Long> {

    /**
     * is exists.
     *
     * @param name name.
     * @return if exists return true or false.
     */
    boolean existsByName(String name);

    /**
     * find by superior id.
     *
     * @return the result.
     */
    List<Dictionary> findAllBySuperiorIdIsNull();

    /**
     * find by superior id.
     *
     * @param superiorId the pk of superior.
     * @return the result.
     */
    List<Dictionary> findAllBySuperiorId(AggregateReference<Dictionary, Long> superiorId);

    /**
     * Counts the number of records by superior ID.
     *
     * @param superiorIds The pk of superiors.
     * @return The count of records.
     */
    @Query(value = "SELECT superior_id, COUNT(id) as count FROM dictionaries WHERE superior_id IN (:superiorIds) GROUP BY superior_id",
            rowMapperClass = SuperiorCountRowMapper.class)
    List<Object[]> countBySuperiorIdsGrouped(@Param("superiorIds") Collection<Long> superiorIds);

    /**
     * Counts the number of records by superior ID.
     *
     * @param superiorId The superior ID.
     * @return The count of records.
     */
    long countBySuperiorId(AggregateReference<Dictionary, Long> superiorId);

    /**
     * enable a record by pk..
     *
     * @param id the pk.
     * @return result.
     */
    @Modifying
    @Query("UPDATE dictionaries SET enabled = CASE WHEN enabled = true THEN false ELSE true END WHERE id = :id")
    int updateEnabledById(Long id);
}
