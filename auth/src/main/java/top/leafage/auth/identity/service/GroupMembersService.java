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

import top.leafage.auth.identity.domain.GroupMembers;

import java.util.List;
import java.util.Set;

/**
 * group members service.
 *
 * @author wq li
 */
public interface GroupMembersService {

    /**
     * 查询 group 的成员.
     *
     * @param groupId the pk of group.
     * @return 数据集
     */
    List<GroupMembers> members(Long groupId);

    /**
     * 保存 group-members 关系.
     *
     * @param groupId   group id
     * @param usernames usernames
     * @return 结果集
     */
    List<GroupMembers> relation(Long groupId, Set<String> usernames);

    /**
     * 移除 group-members 关系.
     *
     * @param groupId   group id
     * @param usernames usernames
     */
    void removeRelation(Long groupId, Set<String> usernames);
}
