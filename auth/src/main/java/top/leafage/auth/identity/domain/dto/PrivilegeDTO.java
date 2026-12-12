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

package top.leafage.auth.identity.domain.dto;

import jakarta.validation.constraints.NotBlank;
import org.springframework.data.jdbc.core.mapping.AggregateReference;
import top.leafage.auth.identity.domain.Privilege;
import top.leafage.auth.identity.domain.PrivilegeActions;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * vo class for privilege.
 *
 * @author wq li
 */
public class PrivilegeDTO {

    @NotBlank
    private String name;

    private Long superiorId;

    @NotBlank
    private String path;

    private String redirect;

    private String component;

    @NotBlank
    private String icon;

    private Set<String> actions;


    public static Privilege toEntity(PrivilegeDTO dto) {
        return new Privilege(
                dto.getName(),
                toReference(dto.getSuperiorId()),
                dto.getPath(),
                dto.getRedirect(),
                dto.getComponent(),
                dto.getIcon(),
                toActions(dto.getActions())
        );
    }

    public void applyTo(Privilege entity) {
        entity.setName(this.name);
        entity.setSuperiorId(toReference(this.superiorId));
        entity.setPath(this.path);
        entity.setRedirect(this.redirect);
        entity.setComponent(this.component);
        entity.setIcon(this.icon);
        entity.setActions(toActions(this.actions));
    }

    private static AggregateReference<Privilege, Long> toReference(Long id) {
        return id == null ? null : AggregateReference.to(id);
    }

    private static Set<PrivilegeActions> toActions(Set<String> actions) {
        return actions == null ? null
                : actions.stream().map(PrivilegeActions::new).collect(Collectors.toSet());
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getSuperiorId() {
        return superiorId;
    }

    public void setSuperiorId(Long superiorId) {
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

    public Set<String> getActions() {
        return actions;
    }

    public void setActions(Set<String> actions) {
        this.actions = actions;
    }

}
