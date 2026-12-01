/*
 * Copyright (c) 2025.  little3201.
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
 */
-- ----------------------------
-- Table structure for file_records
-- ----------------------------
DROP TABLE IF EXISTS "public"."file_records";
CREATE TABLE "public"."file_records"
(
    "id"                 int8         NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "name"               varchar(50)  NOT NULL,
    "type"               varchar(255),
    "path"               varchar(255),
    "size"               float4,
    "description"        varchar(255),
    "enabled"            bool         NOT NULL DEFAULT true,
    "created_by"         varchar(50),
    "created_date"       timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "last_modified_by"   varchar(50),
    "last_modified_date" timestamp(6)
)
;
COMMENT
ON COLUMN "public"."file_records"."id" IS '主键';
COMMENT
ON COLUMN "public"."file_records"."name" IS '名称';
COMMENT
ON COLUMN "public"."file_records"."type" IS '类型';
COMMENT
ON COLUMN "public"."file_records"."path" IS '路径';
COMMENT
ON COLUMN "public"."file_records"."size" IS '大小';
COMMENT
ON COLUMN "public"."file_records"."description" IS '描述';
COMMENT
ON COLUMN "public"."file_records"."enabled" IS '是否启用';
COMMENT
ON COLUMN "public"."file_records"."created_by" IS '创建者';
COMMENT
ON COLUMN "public"."file_records"."created_date" IS '创建时间';
COMMENT
ON COLUMN "public"."file_records"."last_modified_by" IS '最后修改者';
COMMENT
ON COLUMN "public"."file_records"."last_modified_date" IS '最后修改时间';
COMMENT
ON TABLE "public"."file_records" IS '文件记录表';
