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

package top.leafage.auth.messages.service;

import top.leafage.auth.messages.domain.vo.MessageInboxVO;
import top.leafage.common.data.jdbc.JdbcCrudService;

/**
 * message inbox service.
 *
 * @author wq li
 */
public interface MessageInboxService extends JdbcCrudService<Object, MessageInboxVO> {

    /**
     * Read
     *
     * @param id the pk of the record.
     * @return the result.
     */
    boolean read(Long id);

    /**
     * Read all
     *
     * @return the result.
     */
    boolean readAll();

    /**
     * Clear all
     *
     */
    void clear();
}
