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
package top.leafage.auth.identity.domain;


import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.data.relational.core.mapping.Table;
import top.leafage.common.data.jdbc.domain.AbstractPersistable;

/**
 * entity class for group roles.
 *
 * @author wq li
 */
@Table(name = "group_roles")
public class GroupRoles extends AbstractPersistable<Long> {

    private AggregateReference<Role, Long> roleId;

    public GroupRoles() {
    }

    public GroupRoles(AggregateReference<Role, Long> roleId) {
        this.roleId = roleId;
    }

    public AggregateReference<Role, Long> getRoleId() {
        return roleId;
    }

    public void setRoleId(AggregateReference<Role, Long> roleId) {
        this.roleId = roleId;
    }
}
