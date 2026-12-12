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

package top.leafage.hypervisor.platform.domain;


import org.springframework.data.jdbc.core.mapping.AggregateReference;
import org.springframework.data.relational.core.mapping.Table;
import top.leafage.common.data.jdbc.domain.AbstractAuditable;

/**
 * entity class for dictionary.
 *
 * @author wq li
 */
@Table(name = "dictionaries")
public class Dictionary extends AbstractAuditable<String, Long> {

    private String name;

    private AggregateReference<Dictionary, Long> superiorId;


    private boolean enabled = true;


    public Dictionary() {
    }

    public Dictionary(String name, Long superiorId) {
        this.name = name;
        this.superiorId = AggregateReference.to(superiorId);
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public AggregateReference<Dictionary, Long> getSuperiorId() {
        return superiorId;
    }

    public void setSuperiorId(AggregateReference<Dictionary, Long> superiorId) {
        this.superiorId = superiorId;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
