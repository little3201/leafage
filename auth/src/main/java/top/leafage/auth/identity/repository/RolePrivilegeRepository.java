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
 */
package top.leafage.auth.identity.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import top.leafage.auth.identity.domain.Role;
import top.leafage.auth.identity.domain.RolePrivilege;

import java.util.List;

/**
 * role privileges repository.
 *
 * @author wq li
 */
@Repository
public interface RolePrivilegeRepository extends JpaRepository<RolePrivilege, Long> {

    /**
     * 查询 privilege.
     *
     * @param roleId the pk of privilege.
     * @return the result.
     */
    @Query("""
            SELECT rp 
            FROM RolePrivilege rp 
            LEFT JOIN FETCH rp.privilege p 
            LEFT JOIN FETCH rp.role r 
            WHERE rp.role.id = :roleId
            """)
    List<RolePrivilege> findAllByRoleId(Long roleId);

    /**
     * 查询引用了指定权限的角色.
     *
     * @param privilegeId the pk of privilege.
     * @return the roles that reference the privilege.
     */
    @Query("select distinct rp.role from RolePrivilege rp where rp.privilege.id = :privilegeId")
    List<Role> findRolesByPrivilegeId(@Param("privilegeId") Long privilegeId);

}
