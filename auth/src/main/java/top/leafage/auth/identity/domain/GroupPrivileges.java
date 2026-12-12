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
 * entity class for group privileges.
 *
 * @author wq li
 */
@Table(name = "group_privileges")
public class GroupPrivileges extends AbstractPersistable<Long> {

    private AggregateReference<Group, Long> groupId;

    private AggregateReference<Privilege, Long> privilegeId;

    @MappedCollection(idColumn = "group_privilege_id")
    private Set<GroupPrivilegeActions> actions;

    public GroupPrivileges() {
    }

    public GroupPrivileges(Long groupId, Long privilegeId, Set<GroupPrivilegeActions> actions) {
        this.groupId = AggregateReference.to(groupId);
        this.privilegeId = AggregateReference.to(privilegeId);
        this.actions = actions;
    }

    @JsonIgnore
    public AggregateReference<Group, Long> getGroupId() {
        return groupId;
    }

    public void setGroupId(AggregateReference<Group, Long> groupId) {
        this.groupId = groupId;
    }

    @JsonIgnore
    public AggregateReference<Privilege, Long> getPrivilegeId() {
        return privilegeId;
    }

    public void setPrivilegeId(AggregateReference<Privilege, Long> privilegeId) {
        this.privilegeId = privilegeId;
    }

    public Set<GroupPrivilegeActions> getActions() {
        return actions;
    }

    public void setActions(Set<GroupPrivilegeActions> actions) {
        this.actions = actions;
    }

    @JsonProperty("groupId")
    public Long getGroupIdValue() {
        return groupId == null ? null : groupId.getId();
    }

    @JsonProperty("privilegeId")
    public Long getPrivilegeIdValue() {
        return privilegeId == null ? null : privilegeId.getId();
    }
}
