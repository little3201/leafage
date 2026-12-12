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
import org.springframework.data.relational.core.mapping.MappedCollection;
import org.springframework.data.relational.core.mapping.Table;
import top.leafage.common.data.jdbc.domain.AbstractAuditable;

import java.util.Set;

/**
 * entity class for privilege.
 *
 * @author wq li
 */
@Table(name = "privileges")
public class Privilege extends AbstractAuditable<String, Long> {

    private String name;

    private AggregateReference<Privilege, Long> superiorId;

    private String path;

    private String redirect;

    private String component;

    private String icon;

    @MappedCollection(idColumn = "privilege_id")
    private Set<PrivilegeActions> actions;


    private boolean enabled = true;


    public Privilege() {
    }

    public Privilege(String name, AggregateReference<Privilege, Long> superiorId, String path, String redirect,
                     String component, String icon, Set<PrivilegeActions> actions) {
        this.name = name;
        this.superiorId = superiorId;
        this.path = path;
        this.redirect = redirect;
        this.component = component;
        this.icon = icon;
        this.actions = actions;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public AggregateReference<Privilege, Long> getSuperiorId() {
        return superiorId;
    }

    public void setSuperiorId(AggregateReference<Privilege, Long> superiorId) {
        this.superiorId = superiorId;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getRedirect() {
        return redirect;
    }

    public void setRedirect(String redirect) {
        this.redirect = redirect;
    }

    public String getComponent() {
        return component;
    }

    public void setComponent(String component) {
        this.component = component;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public Set<PrivilegeActions> getActions() {
        return actions;
    }

    public void setActions(Set<PrivilegeActions> actions) {
        this.actions = actions;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
