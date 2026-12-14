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

-- ----------------------------
-- Table structure for operation_logs
-- ----------------------------
DROP TABLE IF EXISTS "public"."operation_logs";
CREATE TABLE "public"."operation_logs"
(
    "id"                 int8         NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "operation"          varchar(255),
    "os"                 varchar(50),
    "browser"            varchar(50),
    "ip"                 inet,
    "location"           varchar(50),
    "body"            varchar(1000),
    "user_agent"         varchar(255),
    "status_code"        int4,
    "response_message"   varchar(255),
    "referer"            varchar(255),
    "session_id"         varchar(50),
    "device_type"        varchar(20),
    "enabled"            bool         NOT NULL DEFAULT true,
    "created_by"         varchar(50),
    "created_date"       timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "last_modified_by"   varchar(50),
    "last_modified_date" timestamp(6),
    "operated_times"     int8
)
;
COMMENT
ON COLUMN "public"."operation_logs"."id" IS '主键';
COMMENT
ON COLUMN "public"."operation_logs"."operation" IS '操作';
COMMENT
ON COLUMN "public"."operation_logs"."os" IS '操作系统';
COMMENT
ON COLUMN "public"."operation_logs"."browser" IS '浏览器';
COMMENT
ON COLUMN "public"."operation_logs"."ip" IS 'IP地址';
COMMENT
ON COLUMN "public"."operation_logs"."location" IS '位置';
COMMENT
ON COLUMN "public"."operation_logs"."body" IS '内容';
COMMENT
ON COLUMN "public"."operation_logs"."user_agent" IS '用户代理信息';
COMMENT
ON COLUMN "public"."operation_logs"."status_code" IS 'HTTP状态码';
COMMENT
ON COLUMN "public"."operation_logs"."response_message" IS '响应消息';
COMMENT
ON COLUMN "public"."operation_logs"."referer" IS '来源页面';
COMMENT
ON COLUMN "public"."operation_logs"."session_id" IS '会话标识符';
COMMENT
ON COLUMN "public"."operation_logs"."device_type" IS '设备类型';
COMMENT
ON COLUMN "public"."operation_logs"."enabled" IS '是否启用';
COMMENT
ON COLUMN "public"."operation_logs"."created_by" IS '创建者';
COMMENT
ON COLUMN "public"."operation_logs"."created_date" IS '创建时间';
COMMENT
ON COLUMN "public"."operation_logs"."last_modified_by" IS '最后修改者';
COMMENT
ON COLUMN "public"."operation_logs"."last_modified_date" IS '最后修改时间';
COMMENT
ON COLUMN "public"."operation_logs"."operated_times" IS '操作时长';
COMMENT
ON TABLE "public"."operation_logs" IS '访问日志表';

-- ----------------------------
-- Table structure for access_logs
-- ----------------------------
DROP TABLE IF EXISTS "public"."access_logs";
CREATE TABLE "public"."access_logs"
(
    "id"                 int8         NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "url"                varchar(127),
    "http_method"        varchar(10),
    "params"             varchar(255),
    "body"               json,
    "ip"                 inet,
    "location"           varchar(64),
    "status_code"        int4,
    "response_times"     int8,
    "response_message"   varchar(255),
    "enabled"            bool         NOT NULL DEFAULT true,
    "created_by"         varchar(64),
    "created_date"       timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "last_modified_by"   varchar(64),
    "last_modified_date" timestamp(6)
)
;
COMMENT
ON COLUMN "public"."access_logs"."id" IS '主键';
COMMENT
ON COLUMN "public"."access_logs"."url" IS '接口';
COMMENT
ON COLUMN "public"."access_logs"."http_method" IS 'http方法';
COMMENT
ON COLUMN "public"."access_logs"."params" IS '参数';
COMMENT
ON COLUMN "public"."access_logs"."body" IS '请求体';
COMMENT
ON COLUMN "public"."access_logs"."ip" IS 'IP地址';
COMMENT
ON COLUMN "public"."access_logs"."location" IS '位置';
COMMENT
ON COLUMN "public"."access_logs"."status_code" IS 'HTTP状态码';
COMMENT
ON COLUMN "public"."access_logs"."response_times" IS '响应时长';
COMMENT
ON COLUMN "public"."access_logs"."response_message" IS '响应消息';
COMMENT
ON COLUMN "public"."access_logs"."enabled" IS '是否启用';
COMMENT
ON COLUMN "public"."access_logs"."created_by" IS '创建者';
COMMENT
ON COLUMN "public"."access_logs"."created_date" IS '创建时间';
COMMENT
ON COLUMN "public"."access_logs"."last_modified_by" IS '最后修改者';
COMMENT
ON COLUMN "public"."access_logs"."last_modified_date" IS '最后修改时间';
COMMENT
ON TABLE "public"."access_logs" IS '访问日志表';

-- ----------------------------
-- Table structure for audit_logs
-- ----------------------------
DROP TABLE IF EXISTS "public"."audit_logs";
CREATE TABLE "public"."audit_logs"
(
    "id"                 int8         NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "operation"          varchar(50)  NOT NULL,
    "resource"           varchar(50)  NOT NULL,
    "old_value"          text,
    "new_value"          text,
    "ip"                 varchar(50)  NOT NULL,
    "location"           varchar(100),
    "status_code"        int4         NOT NULL,
    "enabled"            bool         NOT NULL DEFAULT true,
    "created_by"         varchar(50),
    "created_date"       timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "last_modified_by"   varchar(50),
    "last_modified_date" timestamp(6),
    "operated_times"     int8         NOT NULL
)
;
COMMENT
ON COLUMN "public"."audit_logs"."id" IS '主键，自增';
COMMENT
ON COLUMN "public"."audit_logs"."operation" IS '操作类型';
COMMENT
ON COLUMN "public"."audit_logs"."resource" IS '操作资源';
COMMENT
ON COLUMN "public"."audit_logs"."old_value" IS '旧值（JSON 格式）';
COMMENT
ON COLUMN "public"."audit_logs"."new_value" IS '新值（JSON 格式）';
COMMENT
ON COLUMN "public"."audit_logs"."ip" IS 'IP 地址';
COMMENT
ON COLUMN "public"."audit_logs"."location" IS '位置';
COMMENT
ON COLUMN "public"."audit_logs"."status_code" IS '状态码';
COMMENT
ON COLUMN "public"."audit_logs"."enabled" IS '是否启用';
COMMENT
ON COLUMN "public"."audit_logs"."created_by" IS '创建者';
COMMENT
ON COLUMN "public"."audit_logs"."created_date" IS '创建时间';
COMMENT
ON COLUMN "public"."audit_logs"."last_modified_by" IS '最后修改者';
COMMENT
ON COLUMN "public"."audit_logs"."last_modified_date" IS '最后修改时间';
COMMENT
ON COLUMN "public"."audit_logs"."operated_times" IS '操作时长';
COMMENT
ON TABLE "public"."audit_logs" IS '审计日志表';

-- ----------------------------
-- Table structure for scheduler_logs
-- ----------------------------
DROP TABLE IF EXISTS "public"."scheduler_logs";
CREATE TABLE "public"."scheduler_logs"
(
    "id"                 int8         NOT NULL GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    "name"               varchar(255) NOT NULL,
    "start_time"         timestamp(6),
    "duration"           int8                  DEFAULT 0,
    "next_execute_time"  timestamp(6),
    "status"             varchar(255),
    "record"             varchar(255),
    "enabled"            bool         NOT NULL DEFAULT true,
    "created_by"         varchar(64),
    "created_date"       timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "last_modified_by"   varchar(64),
    "last_modified_date" timestamp(6)
)
;
COMMENT
ON COLUMN "public"."scheduler_logs"."id" IS '主键，自增';
COMMENT
ON COLUMN "public"."scheduler_logs"."name" IS '名称';
COMMENT
ON COLUMN "public"."scheduler_logs"."start_time" IS '开始时间';
COMMENT
ON COLUMN "public"."scheduler_logs"."duration" IS '执行时长';
COMMENT
ON COLUMN "public"."scheduler_logs"."next_execute_time" IS '下次执行时间';
COMMENT
ON COLUMN "public"."scheduler_logs"."status" IS '状态';
COMMENT
ON COLUMN "public"."scheduler_logs"."record" IS '记录';
COMMENT
ON COLUMN "public"."scheduler_logs"."enabled" IS '是否启用';
COMMENT
ON COLUMN "public"."scheduler_logs"."created_by" IS '创建者';
COMMENT
ON COLUMN "public"."scheduler_logs"."created_date" IS '创建时间';
COMMENT
ON COLUMN "public"."scheduler_logs"."last_modified_by" IS '最后修改者';
COMMENT
ON COLUMN "public"."scheduler_logs"."last_modified_date" IS '最后修改时间';
COMMENT
ON TABLE "public"."scheduler_logs" IS '定时任务日志表';
-- ----------------------------
-- Table structure for dictionaries
-- ----------------------------
DROP TABLE IF EXISTS "public"."dictionaries";
CREATE TABLE "public"."dictionaries"
(
    "id"                 int8         NOT NULL GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    "name"               varchar(64)  NOT NULL,
    "superior_id"        int8,
    "description"        varchar(255),
    "enabled"            bool         NOT NULL DEFAULT true,
    "created_by"         varchar(64),
    "created_date"       timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "last_modified_by"   varchar(64),
    "last_modified_date" timestamp(6)
)
;
COMMENT
ON COLUMN "public"."dictionaries"."id" IS '主键';
COMMENT
ON COLUMN "public"."dictionaries"."name" IS '名称';
COMMENT
ON COLUMN "public"."dictionaries"."superior_id" IS '上级ID';
COMMENT
ON COLUMN "public"."dictionaries"."description" IS '描述';
COMMENT
ON COLUMN "public"."dictionaries"."enabled" IS '是否启用';
COMMENT
ON COLUMN "public"."dictionaries"."created_by" IS '创建者';
COMMENT
ON COLUMN "public"."dictionaries"."created_date" IS '创建时间';
COMMENT
ON COLUMN "public"."dictionaries"."last_modified_by" IS '最后修改者';
COMMENT
ON COLUMN "public"."dictionaries"."last_modified_date" IS '最后修改时间';
COMMENT
ON TABLE "public"."dictionaries" IS '字典表';