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

package top.leafage.auth.identity.service;

import top.leafage.auth.identity.domain.UserRoles;
import top.leafage.auth.identity.domain.dto.UserDTO;
import top.leafage.auth.identity.domain.vo.UserVO;
import top.leafage.common.data.jdbc.JdbcCrudService;

import java.util.List;
import java.util.Set;

/**
 * user service.
 *
 * @author wq li
 */
public interface UserService extends JdbcCrudService<UserDTO, UserVO> {

    UserVO fetch();

    /**
     * 查询用户关联的角色.
     *
     * @param userId the pk of user.
     * @return 数据集
     */
    List<UserRoles> roles(Long userId);

    /**
     * 保存 user-roles 关系.
     *
     * @param userId  user id
     * @param roleIds role ids
     * @return 结果集
     */
    List<UserRoles> relationRoles(Long userId, Set<Long> roleIds);

    /**
     * 移除 user-roles 关系.
     *
     * @param userId  user id
     * @param roleIds role ids
     */
    void removeRoles(Long userId, Set<Long> roleIds);
}
