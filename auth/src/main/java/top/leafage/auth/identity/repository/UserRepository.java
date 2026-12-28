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
import org.springframework.data.repository.query.ListQueryByExampleExecutor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import top.leafage.auth.identity.domain.User;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * user repository.
 *
 * @author wq li
 */
@Repository
public interface UserRepository extends ListCrudRepository<User, Long>, ListQueryByExampleExecutor<User> {

    @Query("SELECT * from users WHERE username = :#{principal?.name}")
    Optional<User> findCurrentUser();

    /**
     * is exists.
     *
     * @param username username.
     * @return if exists return true or false.
     */
    boolean existsByUsername(String username);

    /**
     * is exists.
     *
     * @param email username.
     * @return if exists return true or false.
     */
    boolean existsByEmail(String email);

    /**
     * find by username.
     *
     * @param username username.
     * @return the result.
     */
    Optional<User> findByUsername(String username);

    /**
     * find users by usernames.
     *
     * @param usernames usernames.
     * @return the result.
     */
    List<User> findAllByUsernameIn(Collection<String> usernames);

    /**
     * find user with roles by id.
     *
     * @param id the pk.
     * @return the result.
     */
    default Optional<User> findWithRolesById(Long id) {
        return findById(id);
    }

    /**
     * find users by role id.
     *
     * @param roleId role id.
     * @return the result.
     */
    @Query("SELECT DISTINCT u.* FROM users u JOIN user_roles ur ON ur.user_id = u.id WHERE ur.role_id = :roleId")
    List<User> findAllByRoleId(@Param("roleId") Long roleId);

    /**
     * find users by role ids.
     *
     * @param roleIds role ids.
     * @return the result.
     */
    @Query("SELECT DISTINCT u.* FROM users u JOIN user_roles ur ON ur.user_id = u.id WHERE ur.role_id IN (:roleIds)")
    List<User> findByRolesIdIn(@Param("roleIds") Collection<Long> roleIds);

    /**
     * enable a record by pk.
     *
     * @param id the pk.
     * @return result.
     */
    @Modifying
    @Query("UPDATE users SET enabled = CASE WHEN enabled = true THEN false ELSE true END WHERE id = :id")
    int updateEnabledById(Long id);
}
