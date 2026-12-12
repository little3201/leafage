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

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.data.relational.core.mapping.MappedCollection;
import org.springframework.data.relational.core.mapping.Table;
import top.leafage.common.data.jdbc.domain.AbstractPersistable;

import java.util.Set;

/**
 * entity class for role privileges.
 *
 * @author wq li
 */
@Table(name = "role_privileges")
public class RolePrivileges extends AbstractPersistable<Long> {

    private AggregateReference<Role, Long> roleId;

    private AggregateReference<Privilege, Long> privilegeId;

    @MappedCollection(idColumn = "role_privilege_id")
    private Set<RolePrivilegeActions> actions;

    public RolePrivileges() {
    }

    public RolePrivileges(Long roleId, Long privilegeId, Set<RolePrivilegeActions> actions) {
        this.roleId = AggregateReference.to(roleId);
        this.privilegeId = AggregateReference.to(privilegeId);
        this.actions = actions;
    }

    @JsonIgnore
    public AggregateReference<Role, Long> getRoleId() {
        return roleId;
    }

    public void setRoleId(AggregateReference<Role, Long> roleId) {
        this.roleId = roleId;
    }

    @JsonIgnore
    public AggregateReference<Privilege, Long> getPrivilegeId() {
        return privilegeId;
    }

    public void setPrivilegeId(AggregateReference<Privilege, Long> privilegeId) {
        this.privilegeId = privilegeId;
    }

    public Set<RolePrivilegeActions> getActions() {
        return actions;
    }

    public void setActions(Set<RolePrivilegeActions> actions) {
        this.actions = actions;
    }

    @JsonProperty("roleId")
    public Long getRoleIdValue() {
        return roleId == null ? null : roleId.getId();
    }

    @JsonProperty("privilegeId")
    public Long getPrivilegeIdValue() {
        return privilegeId == null ? null : privilegeId.getId();
    }
}
