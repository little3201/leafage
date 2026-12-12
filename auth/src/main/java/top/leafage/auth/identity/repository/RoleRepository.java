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
package top.leafage.auth.identity.repository;


import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import top.leafage.auth.identity.domain.Role;

import java.util.List;

/**
 * role repository.
 *
 * @author wq li
 */
@Repository
public interface RoleRepository extends CrudRepository<Role, Long> {

    /**
     * is exists.
     *
     * @param name name.
     * @return if exists return true or false.
     */
    boolean existsByName(String name);

    /**
     * find roles by member username.
     *
     * @param username username.
     * @return the result.
     */
    @Query("SELECT DISTINCT r.* FROM roles r JOIN role_members rm ON rm.role_id = r.id WHERE rm.username = :username")
    List<Role> findAllByMemberUsername(@Param("username") String username);

    /**
     * enable a record by pk.
     *
     * @param id the pk.
     * @return result.
     */
    @Modifying
    @Query("UPDATE roles SET enabled = CASE WHEN enabled = true THEN false ELSE true END WHERE id = :id")
    int updateEnabledById(Long id);
}
