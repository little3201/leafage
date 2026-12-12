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
package top.leafage.auth.identity.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.data.relational.core.mapping.MappedCollection;
import org.springframework.data.relational.core.mapping.Table;
import top.leafage.common.data.jdbc.domain.AbstractPersistable;

import java.util.Set;

/**
 * entity class for user privileges.
 *
 * @author wq li
 */
@Table(name = "user_privileges")
public class UserPrivileges extends AbstractPersistable<Long> {

    private String username;

    private AggregateReference<Privilege, Long> privilegeId;

    @MappedCollection(idColumn = "user_privilege_id")
    private Set<UserPrivilegeActions> actions;

    public UserPrivileges() {
    }

    public UserPrivileges(String username, Long privilegeId, Set<UserPrivilegeActions> actions) {
        this.username = username;
        this.privilegeId = AggregateReference.to(privilegeId);
        this.actions = actions;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    @JsonIgnore
    public AggregateReference<Privilege, Long> getPrivilegeId() {
        return privilegeId;
    }

    public void setPrivilegeId(AggregateReference<Privilege, Long> privilegeId) {
        this.privilegeId = privilegeId;
    }

    public Set<UserPrivilegeActions> getActions() {
        return actions;
    }

    public void setActions(Set<UserPrivilegeActions> actions) {
        this.actions = actions;
    }

    @JsonProperty("privilegeId")
    public Long getPrivilegeIdValue() {
        return privilegeId == null ? null : privilegeId.getId();
    }
}
