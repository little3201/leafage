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

package top.leafage.hypervisor.config;

import org.jspecify.annotations.NullMarked;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jdbc.repository.config.AbstractJdbcConfiguration;
import tools.jackson.databind.json.JsonMapper;
import top.leafage.hypervisor.config.converter.MapToJsonbConverter;
import top.leafage.hypervisor.config.converter.JsonbToMapConverter;

import java.util.List;

/**
 * jdbc configuration
 */
@Configuration(proxyBeanMethods = false)
public class JdbcConfiguration extends AbstractJdbcConfiguration {

    private final JsonMapper jsonMapper;

    public JdbcConfiguration(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @NullMarked
    @Override
    protected List<?> userConverters() {
        return List.of(
                new MapToJsonbConverter(jsonMapper),
                new JsonbToMapConverter(jsonMapper)
        );
    }
}
