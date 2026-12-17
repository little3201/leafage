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

package top.leafage.hypervisor.config.converter;

import org.jspecify.annotations.NonNull;
import org.postgresql.util.PGobject;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.WritingConverter;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@WritingConverter
public class JsonNodeToJsonbConverter implements Converter<JsonNode, PGobject> {

    private final JsonMapper jsonMapper;

    public JsonNodeToJsonbConverter(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @Override
    public PGobject convert(@NonNull JsonNode source) {
        try {
            PGobject target = new PGobject();
            target.setType("jsonb");
            target.setValue(jsonMapper.writeValueAsString(source));
            return target;
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to convert JsonNode to jsonb", e);
        }
    }
}