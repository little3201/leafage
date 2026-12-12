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
import top.leafage.auth.identity.domain.Group;

/**
 * vo class for group.
 *
 * @author wq li
 */
public class GroupDTO {

    @NotBlank
    private String name;

    private Long superiorId;


    public static Group toEntity(GroupDTO dto) {
        return new Group(
                dto.getName(),
                toReference(dto.getSuperiorId())
        );
    }

    public void applyTo(Group entity) {
        entity.setName(this.name);
        entity.setSuperiorId(toReference(this.superiorId));
    }

    private static AggregateReference<Group, Long> toReference(Long id) {
        return id == null ? null : AggregateReference.to(id);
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

}
