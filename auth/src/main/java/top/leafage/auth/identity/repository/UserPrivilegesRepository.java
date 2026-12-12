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

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import top.leafage.auth.identity.domain.UserPrivileges;

import java.util.List;

/**
 * user privileges repository.
 *
 * @author wq li
 */
@Repository
public interface UserPrivilegesRepository extends CrudRepository<UserPrivileges, Long> {

    /**
     * find by role id.
     *
     * @param userId the pk of user.
     * @return the result.
     */
    @Query("SELECT * FROM user_privileges WHERE username = :username")
    List<UserPrivileges> findAllByUsername(@Param("username") String username);

    /**
     * find by privilege id.
     *
     * @param privilegeId the pk of privilege.
     * @return the result.
     */
    @Query("SELECT * FROM user_privileges WHERE privilege_id = :privilegeId")
    List<UserPrivileges> findAllByPrivilegeId(@Param("privilegeId") Long privilegeId);

}
