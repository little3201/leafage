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
package top.leafage.auth.identity.domain.dto;

import org.springframework.data.jdbc.core.mapping.AggregateReference;
import top.leafage.auth.identity.domain.Privilege;
import top.leafage.auth.identity.domain.PrivilegeAction;

import java.util.Set;
import java.util.stream.Collectors;


/**
 * dto class for privilege actions.
 *
 * @author wq li
 */
public class PrivilegeActionsDTO {

    private Long privilegeId;

    private String name;

    private Set<String> actions;


    public static Privilege toEntity(PrivilegeDTO dto) {
        Set<PrivilegeAction> privilegeActions = dto.getActions().stream().map(PrivilegeAction::new)
                .collect(Collectors.toSet());
        return new Privilege(
                dto.getName(),
                AggregateReference.to(dto.getSuperiorId()),
                dto.getPath(),
                dto.getRedirect(),
                dto.getComponent(),
                privilegeActions
        );
    }

    public Long getPrivilegeId() {
        return privilegeId;
    }

    public void setPrivilegeId(Long privilegeId) {
        this.privilegeId = privilegeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Set<String> getActions() {
        return actions;
    }

    public void setActions(Set<String> actions) {
        this.actions = actions;
    }
}