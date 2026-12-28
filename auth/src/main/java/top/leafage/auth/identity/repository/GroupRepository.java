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
package top.leafage.auth.identity.repository;

import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import top.leafage.auth.identity.domain.Group;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * group repository.
 *
 * @author wq li
 */
@Repository
public interface GroupRepository extends ListCrudRepository<Group, Long> {

    /**
     * is exists.
     *
     * @param name name.
     * @return if exists return true or false.
     */
    boolean existsByName(String name);

    /**
     * find groups by member username.
     *
     * @param username username.
     * @return the result.
     */
    @Query("SELECT DISTINCT g.* FROM groups g JOIN group_members gm ON gm.group_id = g.id WHERE gm.username = :username")
    List<Group> findAllByMemberUsername(@Param("username") String username);

    /**
     * find groups by role id.
     *
     * @param roleId role id.
     * @return the result.
     */
    @Query("SELECT DISTINCT g.* FROM groups g JOIN group_roles gr ON gr.group_id = g.id WHERE gr.role_id = :roleId")
    List<Group> findAllByRoleId(@Param("roleId") Long roleId);

    /**
     * enable a record by pk.
     *
     * @param id the pk.
     * @return result.
     */
    @Modifying
    @Query("UPDATE groups SET enabled = CASE WHEN enabled = true THEN false ELSE true END WHERE id = :id")
    int updateEnabledById(Long id);

    @Modifying
    @Query("UPDATE groups SET enabled = true WHERE id = :id")
    int enableById(Long id);

    @Modifying
    @Query("UPDATE groups SET enabled = false WHERE id = :id")
    int disableById(Long id);

    /**
     * find group with members by id.
     *
     * @param id the pk.
     * @return the result.
     */
    default Optional<Group> findWithMembersById(Long id) {
        return findById(id);
    }

    /**
     * find groups with members by ids.
     *
     * @param ids the pks.
     * @return the result.
     */
    default List<Group> findWithMembersByIdIn(Collection<Long> ids) {
        return findAllById(ids);
    }

    /**
     * find group with roles by id.
     *
     * @param id the pk.
     * @return the result.
     */
    default Optional<Group> findWithRolesById(Long id) {
        return findById(id);
    }
}
