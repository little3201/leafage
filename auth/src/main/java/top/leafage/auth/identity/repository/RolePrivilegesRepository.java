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
import top.leafage.auth.identity.domain.RolePrivileges;

import java.util.List;
import java.util.Optional;

/**
 * role privileges repository.
 *
 * @author wq li
 */
@Repository
public interface RolePrivilegesRepository extends CrudRepository<RolePrivileges, Long> {

    /**
     * find by role id.
     *
     * @param roleId the pk of privilege.
     * @return the result.
     */
    @Query("SELECT * FROM role_privileges WHERE role_id = :roleId")
    List<RolePrivileges> findAllByRoleId(@Param("roleId") Long roleId);

    /**
     * 根据role, privilege查
     *
     * @param roleId the pk of privilege.
     * @return the result.
     */
    @Query("SELECT * FROM role_privileges WHERE role_id = :roleId AND privilege_id = :privilegeId")
    Optional<RolePrivileges> findByRoleIdAndPrivilegeId(@Param("roleId") Long roleId,
                                                        @Param("privilegeId") Long privilegeId);

    /**
     * find by privilege id.
     *
     * @param privilegeId the pk of privilege.
     * @return the result.
     */
    @Query("SELECT * FROM role_privileges WHERE privilege_id = :privilegeId")
    List<RolePrivileges> findAllByPrivilegeId(@Param("privilegeId") Long privilegeId);

}
