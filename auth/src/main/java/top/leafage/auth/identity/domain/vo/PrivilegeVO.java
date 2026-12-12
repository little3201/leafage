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
package top.leafage.auth.identity.domain.vo;

import top.leafage.auth.identity.domain.Privilege;
import top.leafage.auth.identity.domain.PrivilegeActions;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * vo class for privilege.
 *
 * @author wq li
 */
public record PrivilegeVO(
        Long id,
        String name,
        Long superiorId,
        String path,
        String redirect,
        String component,
        String icon,
        Set<String> actions,
        boolean enabled,
        long count
) {
    public static PrivilegeVO from(Privilege entity) {
        return from(entity, 0);
    }

    public static PrivilegeVO from(Privilege entity, long count) {
        return new PrivilegeVO(
                entity.getId(),
                entity.getName(),
                entity.getSuperiorId() == null ? null : entity.getSuperiorId().getId(),
                entity.getPath(),
                entity.getRedirect(),
                entity.getComponent(),
                entity.getIcon(),
                entity.getActions() == null ? Set.of()
                        : entity.getActions().stream().map(PrivilegeActions::getAction)
                        .collect(Collectors.toSet()),
                entity.isEnabled(),
                count
        );
    }
}
