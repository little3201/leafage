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
package top.leafage.auth.identity.domain;

import jakarta.persistence.*;
import org.jspecify.annotations.NonNull;
import org.springframework.data.jpa.domain.AbstractPersistable;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

/**
 * entity class for group privileges.
 *
 * @author wq li
 */
@Entity
@Table(name = "group_privileges")
public class GroupPrivilege extends AbstractPersistable<@NonNull Long> {

    /**
     * actions
     */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "group_privilege_actions", joinColumns = @JoinColumn(name = "group_privilege_id"))
    @Column(name = "action")
    private final Set<String> actions = new HashSet<>();

    /**
     * group
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "group_id", nullable = false)
    private Group group;

    /**
     * privilege
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "privilege_id", nullable = false)
    private Privilege privilege;

    public GroupPrivilege() {
    }

    public GroupPrivilege(Group group, Privilege privilege, Set<String> actions) {
        this.group = group;
        this.privilege = privilege;
        this.updateActions(actions);
    }

    public Group getGroup() {
        return group;
    }

    public void setGroup(Group group) {
        this.group = group;
    }

    public Privilege getPrivilege() {
        return privilege;
    }

    public void setPrivilege(Privilege privilege) {
        this.privilege = privilege;
    }

    public Set<String> getActions() {
        return Set.copyOf(actions);
    }

    public void updateActions(Collection<String> actions) {
        this.actions.clear();

        if (actions != null && !actions.isEmpty()) {
            this.actions.addAll(actions);
        }
    }

    public void removeAction(String action) {
        this.actions.remove(action);
    }

    public boolean hasNoActions() {
        return this.actions.isEmpty();
    }
}
