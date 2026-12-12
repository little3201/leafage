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
import top.leafage.auth.identity.domain.GroupPrivileges;

import java.util.List;
import java.util.Optional;

/**
 * group privileges repository.
 *
 * @author wq li
 */
@Repository
public interface GroupPrivilegesRepository extends CrudRepository<GroupPrivileges, Long> {

    /**
     * 根据group查privilege
     *
     * @param groupId the pk of privilege.
     * @return the result.
     */
    @Query("SELECT * FROM group_privileges WHERE group_id = :groupId")
    List<GroupPrivileges> findAllByGroupId(@Param("groupId") Long groupId);

    /**
     * 根据group, privilege查
     *
     * @param groupId the pk of privilege.
     * @return the result.
     */
    @Query("SELECT * FROM group_privileges WHERE group_id = :groupId AND privilege_id = :privilegeId")
    Optional<GroupPrivileges> findByGroupIdAndPrivilegeId(@Param("groupId") Long groupId,
                                                          @Param("privilegeId") Long privilegeId);

    /**
     * 根据privilege查group
     *
     * @param privilegeId the pk of privilege.
     * @return the result.
     */
    @Query("SELECT * FROM group_privileges WHERE privilege_id = :privilegeId")
    List<GroupPrivileges> findAllByPrivilegeId(@Param("privilegeId") Long privilegeId);

}
