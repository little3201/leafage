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

import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;
import top.leafage.auth.identity.domain.Group;
import top.leafage.auth.identity.domain.GroupRoles;
import top.leafage.auth.identity.domain.Role;

import java.util.List;

/**
 * group members repository.
 *
 * @author wq li
 */
@Repository
public interface GroupRolesRepository extends ListCrudRepository<GroupRoles, Long> {

    /**
     * find by role id.
     *
     * @param roleId role id
     * @return the result.
     */
    List<GroupRoles> findAllByRoleId(AggregateReference<Role, Long> roleId);

    /**
     * find by group id.
     *
     * @param groupId group id
     * @return the result.
     */
    List<GroupRoles> findAllByGroupId(AggregateReference<Group, Long> groupId);
}
