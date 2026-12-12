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
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.MappedCollection;
import org.springframework.data.relational.core.mapping.Table;
import top.leafage.common.data.jdbc.domain.AbstractAuditable;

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
    private Set<GroupMembers> members;

    @MappedCollection(idColumn = "group_id")
    private Set<GroupAuthorities> authorities;

    @MappedCollection(idColumn = "group_id")
    private Set<GroupRoles> roles;

    private boolean enabled = true;


    public Group() {
    }

    public Group(String name, AggregateReference<Group, Long> superiorId) {
        this.name = name;
        this.superiorId = superiorId;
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

    public Set<GroupMembers> getMembers() {
        return members;
    }

    public void setMembers(Set<GroupMembers> members) {
        this.members = members;
    }

    public Set<GroupAuthorities> getAuthorities() {
        return authorities;
    }

    public void setAuthorities(Set<GroupAuthorities> authorities) {
        this.authorities = authorities;
    }

    public Set<GroupRoles> getRoles() {
        return roles;
    }

    public void setRoles(Set<GroupRoles> roles) {
        this.roles = roles;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
