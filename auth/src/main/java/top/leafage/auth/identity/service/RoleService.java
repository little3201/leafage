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
package top.leafage.auth.identity.service;

import top.leafage.auth.identity.domain.dto.PrivilegeActionsDTO;
import top.leafage.auth.identity.domain.dto.RoleDTO;
import top.leafage.auth.identity.domain.vo.PrivilegeActionsVO;
import top.leafage.auth.identity.domain.vo.RoleVO;
import top.leafage.common.data.jdbc.JdbcCrudService;

import java.util.Collection;
import java.util.List;

/**
 * role service.
 *
 * @author wq li
 */
public interface RoleService extends JdbcCrudService<RoleDTO, RoleVO> {

    /**
     * 添加 privilege
     *
     * @param id   the pk of role.
     * @param dtos privilege actions dto.
     */
    void authorize(Long id, Collection<PrivilegeActionsDTO> dtos);

    /**
     * 查询 privilege
     *
     * @param id the pk of role.
     * @return 数据集
     */
    List<PrivilegeActionsVO> privileges(Long id);
}
