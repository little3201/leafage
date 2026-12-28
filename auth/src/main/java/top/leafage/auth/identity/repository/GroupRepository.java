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

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;
import top.leafage.auth.identity.domain.Group;
import top.leafage.auth.identity.domain.Role;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * group repository.
 *
 * @author wq li
 */
@Repository
public interface GroupRepository extends JpaRepository<Group, Long>, JpaSpecificationExecutor<Group> {

    /**
     * 查询关联
     *
     * @param role the role.
     * @return result.
     */
    List<Group> findDisctinctByRolesContaining(Role role);

    /**
     * 查询 members
     *
     * @param id the pk of group.
     * @return result.
     */
    @EntityGraph(attributePaths = "members")
    Optional<Group> findWithMembersById(Long id);

    /**
     * 查询 members
     *
     * @param ids the pk of group.
     * @return result.
     */
    @EntityGraph(attributePaths = "members")
    List<Group> findWithMembersByIdIn(Collection<Long> ids);

    /**
     * 查询 roles
     *
     * @param id the pk of group.
     * @return result.
     */
    @EntityGraph(attributePaths = "roles")
    Optional<Group> findWithRolesById(Long id);

    /**
     * is exists.
     *
     * @param name name.
     * @return if exists return true or false.
     */
    boolean existsByName(String name);
}
