/*
 *
 *  * Copyright(c) 2019-present the original author or authors.
 *  *
 *  * Licensed under the Apache License, Version 2.0 (the "License");
 *  * you may not use this file except in compliance with the License.
 *  * You may obtain a copy of the License at
 *  *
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
import org.springframework.data.relational.core.mapping.MappedCollection;
import org.springframework.data.relational.core.mapping.Table;
import top.leafage.common.data.jdbc.domain.AbstractPersistable;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * entity class for group privileges.
 *
 * @author wq li
 */
@Table(name = "group_privileges")
public class GroupPrivilege extends AbstractPersistable<Long> {

    private AggregateReference<Privilege, Long> privilegeId;

    @MappedCollection(idColumn = "group_privilege_id")
    private Set<GroupPrivilegeAction> actions;

    public GroupPrivilege() {
    }

    public GroupPrivilege(Long privilegeId, Set<String> actions) {
        this.privilegeId = AggregateReference.to(privilegeId);
        updateActions(actions);
    }

    public void updateActions(Set<String> actions) {
        this.actions = actions == null ? new HashSet<>()
                : actions.stream().map(GroupPrivilegeAction::new).collect(Collectors.toSet());
    }

    public AggregateReference<Privilege, Long> getPrivilegeId() {
        return privilegeId;
    }

    public void setPrivilegeId(AggregateReference<Privilege, Long> privilegeId) {
        this.privilegeId = privilegeId;
    }

    public Set<GroupPrivilegeAction> getActions() {
        return actions;
    }

    public void setActions(Set<GroupPrivilegeAction> actions) {
        this.actions = actions;
    }

}
