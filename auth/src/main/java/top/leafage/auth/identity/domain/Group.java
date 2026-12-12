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
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.MappedCollection;
import org.springframework.data.relational.core.mapping.Table;
import top.leafage.common.data.jdbc.domain.AbstractAuditable;

import java.util.HashSet;
import java.util.Set;

/**
 * entity class for group.
 *
 * @author wq li
 */
@Table(name = "groups")
public class Group extends AbstractAuditable<String, Long> {

    @Column(value = "group_name")
    private String name;

    private AggregateReference<Group, Long> superiorId;

    @MappedCollection(idColumn = "group_id")
    private Set<GroupMember> members;

    @MappedCollection(idColumn = "group_id")
    private Set<GroupAuthority> authorities;

    @MappedCollection(idColumn = "group_id")
    private Set<GroupRole> roles;

    @MappedCollection(idColumn = "group_id")
    private Set<GroupPrivilege> groupPrivileges;

    private boolean enabled = true;


    public Group() {
    }

    public Group(String name, AggregateReference<Group, Long> superiorId) {
        this.name = name;
        this.superiorId = superiorId;
    }

    public void addMember(User user) {
        if (members == null) {
            members = new HashSet<>();
        }
        boolean exists = members.stream()
                .anyMatch(member -> user.getUsername().equals(member.getUsername()));
        if (!exists) {
            members.add(new GroupMember(user.getUsername()));
        }
    }

    public void removeMember(User user) {
        if (members != null) {
            members.removeIf(member -> user.getUsername().equals(member.getUsername()));
        }
    }

    public void addRole(Role role) {
        if (roles == null) {
            roles = new HashSet<>();
        }
        boolean exists = roles.stream()
                .anyMatch(groupRole -> role.getId().equals(groupRole.getRoleId().getId()));
        if (!exists) {
            roles.add(new GroupRole(AggregateReference.to(role.getId())));
        }
    }

    public void removeRole(Role role) {
        if (roles != null) {
            roles.removeIf(groupRole -> role.getId().equals(groupRole.getRoleId().getId()));
        }
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public AggregateReference<Group, Long> getSuperiorId() {
        return superiorId;
    }

    public void setSuperiorId(AggregateReference<Group, Long> superiorId) {
        this.superiorId = superiorId;
    }

    public Set<GroupMember> getMembers() {
        return members;
    }

    public void setMembers(Set<GroupMember> members) {
        this.members = members;
    }

    public Set<GroupAuthority> getAuthorities() {
        return authorities;
    }

    public void setAuthorities(Set<GroupAuthority> authorities) {
        this.authorities = authorities;
    }

    public Set<GroupRole> getRoles() {
        return roles;
    }

    public void setRoles(Set<GroupRole> roles) {
        this.roles = roles;
    }

    public Set<GroupPrivilege> getGroupPrivileges() {
        return groupPrivileges;
    }

    public void setGroupPrivileges(Set<GroupPrivilege> groupPrivileges) {
        this.groupPrivileges = groupPrivileges;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
