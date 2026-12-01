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
-- Table structure for authorities
-- ----------------------------
DROP TABLE IF EXISTS "public"."authorities";
CREATE TABLE "public"."authorities"
(
    "id"        int8        NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "username"  varchar(64) NOT NULL,
    "authority" varchar(64) NOT NULL
)
;
COMMENT
ON COLUMN "public"."authorities"."id" IS '主键';
COMMENT
ON COLUMN "public"."authorities"."username" IS '用户名';
COMMENT
ON COLUMN "public"."authorities"."authority" IS '权限';
COMMENT
ON TABLE "public"."authorities" IS '用户权限表';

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

-- ----------------------------
-- Table structure for group_authorities
-- ----------------------------
DROP TABLE IF EXISTS "public"."group_authorities";
CREATE TABLE "public"."group_authorities"
(
    "id"        int8        NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "group_id"  int8        NOT NULL,
    "authority" varchar(64) NOT NULL
)
;
COMMENT
ON COLUMN "public"."group_authorities"."id" IS '主键';
COMMENT
ON COLUMN "public"."group_authorities"."group_id" IS '用户组ID';
COMMENT
ON COLUMN "public"."group_authorities"."authority" IS '权限';
COMMENT
ON TABLE "public"."group_authorities" IS '用户组权限关系表';

-- ----------------------------
-- Table structure for group_members
-- ----------------------------
DROP TABLE IF EXISTS "public"."group_members";
CREATE TABLE "public"."group_members"
(
    "id"       int8        NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "group_id" int8        NOT NULL,
    "username" varchar(64) NOT NULL
)
;
COMMENT
ON COLUMN "public"."group_members"."id" IS '主键';
COMMENT
ON COLUMN "public"."group_members"."group_id" IS '用户组ID';
COMMENT
ON COLUMN "public"."group_members"."username" IS '用户名';
COMMENT
ON TABLE "public"."group_members" IS '用户组成员关系表';

-- ----------------------------
-- Table structure for group_privilege_actions
-- ----------------------------
DROP TABLE IF EXISTS "public"."group_privilege_actions";
CREATE TABLE "public"."group_privilege_actions"
(
    "id"                 int8         NOT NULL GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    "group_privilege_id" int8         NOT NULL,
    "action"             varchar(127) NOT NULL
)
;
COMMENT
ON COLUMN "public"."group_privilege_actions"."id" IS '主键';
COMMENT
ON COLUMN "public"."group_privilege_actions"."group_privilege_id" IS '分组权限ID';
COMMENT
ON COLUMN "public"."group_privilege_actions"."action" IS '权限ID';
COMMENT
ON TABLE "public"."group_privilege_actions" IS '分组权限操作表';

-- ----------------------------
-- Table structure for group_privileges
-- ----------------------------
DROP TABLE IF EXISTS "public"."group_privileges";
CREATE TABLE "public"."group_privileges"
(
    "id"           int8 NOT NULL GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    "group_id"     int8 NOT NULL,
    "privilege_id" int8 NOT NULL
)
;
COMMENT
ON COLUMN "public"."group_privileges"."id" IS '主键';
COMMENT
ON COLUMN "public"."group_privileges"."group_id" IS '分组ID';
COMMENT
ON COLUMN "public"."group_privileges"."privilege_id" IS '权限ID';
COMMENT
ON TABLE "public"."group_privileges" IS '分组权限关系表';

-- ----------------------------
-- Table structure for group_roles
-- ----------------------------
DROP TABLE IF EXISTS "public"."group_roles";
CREATE TABLE "public"."group_roles"
(
    "id"       int8 NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "group_id" int8 NOT NULL,
    "role_id"  int8 NOT NULL
)
;
COMMENT
ON COLUMN "public"."group_roles"."id" IS '主键';
COMMENT
ON COLUMN "public"."group_roles"."group_id" IS '用户组ID';
COMMENT
ON COLUMN "public"."group_roles"."role_id" IS '角色ID';
COMMENT
ON TABLE "public"."group_roles" IS '用户组角色关系表';

-- ----------------------------
-- Table structure for groups
-- ----------------------------
DROP TABLE IF EXISTS "public"."groups";
CREATE TABLE "public"."groups"
(
    "id"                 int8         NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "group_name"         varchar(64)  NOT NULL,
    "description"        varchar(255),
    "enabled"            bool         NOT NULL DEFAULT true,
    "created_by"         varchar(64),
    "created_date"       timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "last_modified_by"   varchar(64),
    "last_modified_date" timestamp(6),
    "superior_id"        int8
)
;
COMMENT
ON COLUMN "public"."groups"."id" IS '主键';
COMMENT
ON COLUMN "public"."groups"."group_name" IS '名称';
COMMENT
ON COLUMN "public"."groups"."description" IS '描述';
COMMENT
ON COLUMN "public"."groups"."enabled" IS '是否启用';
COMMENT
ON COLUMN "public"."groups"."created_by" IS '创建者';
COMMENT
ON COLUMN "public"."groups"."created_date" IS '创建时间';
COMMENT
ON COLUMN "public"."groups"."last_modified_by" IS '最后修改者';
COMMENT
ON COLUMN "public"."groups"."last_modified_date" IS '最后修改时间';
COMMENT
ON COLUMN "public"."groups"."superior_id" IS '上级ID';
COMMENT
ON TABLE "public"."groups" IS '用户组表';

-- ----------------------------
-- Table structure for messages
-- ----------------------------
DROP TABLE IF EXISTS "public"."messages";
CREATE TABLE "public"."messages"
(
    "id"                 int8         NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "title"              varchar(64)  NOT NULL,
    "body"            text,
    "unread"             bool         NOT NULL DEFAULT false,
    "receiver"           varchar(64)  NOT NULL,
    "description"        varchar(255),
    "enabled"            bool         NOT NULL DEFAULT true,
    "created_by"         varchar(64),
    "created_date"       timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "last_modified_by"   varchar(64)  NOT NULL,
    "last_modified_date" timestamp(6)
)
;
COMMENT
ON COLUMN "public"."messages"."id" IS '主键';
COMMENT
ON COLUMN "public"."messages"."title" IS '标题';
COMMENT
ON COLUMN "public"."messages"."body" IS '内容';
COMMENT
ON COLUMN "public"."messages"."unread" IS '是否未读';
COMMENT
ON COLUMN "public"."messages"."receiver" IS '接收者';
COMMENT
ON COLUMN "public"."messages"."description" IS '描述';
COMMENT
ON COLUMN "public"."messages"."enabled" IS '是否启用';
COMMENT
ON COLUMN "public"."messages"."created_by" IS '创建者';
COMMENT
ON COLUMN "public"."messages"."created_date" IS '创建时间';
COMMENT
ON COLUMN "public"."messages"."last_modified_by" IS '最后修改者';
COMMENT
ON COLUMN "public"."messages"."last_modified_date" IS '最后修改时间';
COMMENT
ON TABLE "public"."messages" IS '消息表';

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
-- Table structure for privilege_actions
-- ----------------------------
DROP TABLE IF EXISTS "public"."privilege_actions";
CREATE TABLE "public"."privilege_actions"
(
    "id"           int8        NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "privilege_id" int8        NOT NULL,
    "action"       varchar(50) NOT NULL
)
;
COMMENT
ON COLUMN "public"."privilege_actions"."id" IS '主键';
COMMENT
ON COLUMN "public"."privilege_actions"."privilege_id" IS '权限ID';
COMMENT
ON COLUMN "public"."privilege_actions"."action" IS '操作';
COMMENT
ON TABLE "public"."privilege_actions" IS '权限操作表';

-- ----------------------------
-- Table structure for privileges
-- ----------------------------
DROP TABLE IF EXISTS "public"."privileges";
CREATE TABLE "public"."privileges"
(
    "id"                 int8         NOT NULL GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    "superior_id"        int8,
    "name"               varchar(64)  NOT NULL,
    "path"               varchar(127),
    "redirect"           varchar(255),
    "component"          varchar(255),
    "icon"               varchar(127),
    "description"        varchar(255),
    "enabled"            bool         NOT NULL DEFAULT true,
    "created_by"         varchar(64),
    "created_date"       timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "last_modified_by"   varchar(64),
    "last_modified_date" timestamp(6)
)
;
COMMENT
ON COLUMN "public"."privileges"."id" IS '主键';
COMMENT
ON COLUMN "public"."privileges"."superior_id" IS '上级ID';
COMMENT
ON COLUMN "public"."privileges"."name" IS '名称';
COMMENT
ON COLUMN "public"."privileges"."path" IS '路径';
COMMENT
ON COLUMN "public"."privileges"."redirect" IS '跳转路径';
COMMENT
ON COLUMN "public"."privileges"."component" IS '组件路径';
COMMENT
ON COLUMN "public"."privileges"."icon" IS '图标';
COMMENT
ON COLUMN "public"."privileges"."description" IS '描述';
COMMENT
ON COLUMN "public"."privileges"."enabled" IS '是否启用';
COMMENT
ON COLUMN "public"."privileges"."created_by" IS '创建者';
COMMENT
ON COLUMN "public"."privileges"."created_date" IS '创建时间';
COMMENT
ON COLUMN "public"."privileges"."last_modified_by" IS '最后修改者';
COMMENT
ON COLUMN "public"."privileges"."last_modified_date" IS '最后修改时间';
COMMENT
ON TABLE "public"."privileges" IS '权限表';

-- ----------------------------
-- Table structure for role_members
-- ----------------------------
DROP TABLE IF EXISTS "public"."role_members";
CREATE TABLE "public"."role_members"
(
    "id"       int8        NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "role_id"  int8        NOT NULL,
    "username" varchar(50) NOT NULL
)
;
COMMENT
ON COLUMN "public"."role_members"."id" IS '主键';
COMMENT
ON COLUMN "public"."role_members"."role_id" IS '角色ID';
COMMENT
ON COLUMN "public"."role_members"."username" IS '用户名';
COMMENT
ON TABLE "public"."role_members" IS '角色成员关系表';

-- ----------------------------
-- Table structure for role_privilege_actions
-- ----------------------------
DROP TABLE IF EXISTS "public"."role_privilege_actions";
CREATE TABLE "public"."role_privilege_actions"
(
    "id"                int8         NOT NULL GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    "role_privilege_id" int8         NOT NULL,
    "action"            varchar(127) NOT NULL
)
;
COMMENT
ON COLUMN "public"."role_privilege_actions"."id" IS '主键';
COMMENT
ON COLUMN "public"."role_privilege_actions"."role_privilege_id" IS '角色权限ID';
COMMENT
ON COLUMN "public"."role_privilege_actions"."action" IS '权限ID';
COMMENT
ON TABLE "public"."role_privilege_actions" IS '角色权限操作表';

-- ----------------------------
-- Table structure for role_privileges
-- ----------------------------
DROP TABLE IF EXISTS "public"."role_privileges";
CREATE TABLE "public"."role_privileges"
(
    "id"           int8 NOT NULL GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    "role_id"      int8 NOT NULL,
    "privilege_id" int8 NOT NULL
)
;
COMMENT
ON COLUMN "public"."role_privileges"."id" IS '主键';
COMMENT
ON COLUMN "public"."role_privileges"."role_id" IS '角色ID';
COMMENT
ON COLUMN "public"."role_privileges"."privilege_id" IS '权限ID';
COMMENT
ON TABLE "public"."role_privileges" IS '角色权限关系表';

-- ----------------------------
-- Table structure for roles
-- ----------------------------
DROP TABLE IF EXISTS "public"."roles";
CREATE TABLE "public"."roles"
(
    "id"                 int8         NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "name"               varchar(50)  NOT NULL,
    "description"        varchar(255),
    "enabled"            bool         NOT NULL DEFAULT true,
    "created_by"         varchar(50),
    "created_date"       timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "last_modified_by"   varchar(50),
    "last_modified_date" timestamp(6)
)
;
COMMENT
ON COLUMN "public"."roles"."id" IS '主键';
COMMENT
ON COLUMN "public"."roles"."name" IS '名称';
COMMENT
ON COLUMN "public"."roles"."description" IS '描述';
COMMENT
ON COLUMN "public"."roles"."enabled" IS '是否启用';
COMMENT
ON COLUMN "public"."roles"."created_by" IS '创建者';
COMMENT
ON COLUMN "public"."roles"."created_date" IS '创建时间';
COMMENT
ON COLUMN "public"."roles"."last_modified_by" IS '最后修改者';
COMMENT
ON COLUMN "public"."roles"."last_modified_date" IS '最后修改时间';
COMMENT
ON TABLE "public"."roles" IS '角色表';

-- ----------------------------
-- Table structure for user_privilege_actions
-- ----------------------------
DROP TABLE IF EXISTS "public"."user_privilege_actions";
CREATE TABLE "public"."user_privilege_actions"
(
    "id"                int8         NOT NULL GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    "user_privilege_id" int8         NOT NULL,
    "action"            varchar(127) NOT NULL
)
;
COMMENT
ON COLUMN "public"."user_privilege_actions"."id" IS '主键';
COMMENT
ON COLUMN "public"."user_privilege_actions"."user_privilege_id" IS '用户权限ID';
COMMENT
ON COLUMN "public"."user_privilege_actions"."action" IS '权限ID';
COMMENT
ON TABLE "public"."user_privilege_actions" IS '用户权限操作表';

-- ----------------------------
-- Table structure for user_privileges
-- ----------------------------
DROP TABLE IF EXISTS "public"."user_privileges";
CREATE TABLE "public"."user_privileges"
(
    "id"           int8        NOT NULL GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
    "username"     varchar(64) NOT NULL,
    "privilege_id" int8        NOT NULL
)
;
COMMENT
ON COLUMN "public"."user_privileges"."id" IS '主键';
COMMENT
ON COLUMN "public"."user_privileges"."username" IS '账号';
COMMENT
ON COLUMN "public"."user_privileges"."privilege_id" IS '权限ID';
COMMENT
ON TABLE "public"."user_privileges" IS '用户权限关系表';

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS "public"."users";
CREATE TABLE "public"."users"
(
    "id"                     int8         NOT NULL GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    "username"               varchar(64)  NOT NULL,
    "password"               varchar(100) NOT NULL,
    "firstname"              varchar(64),
    "lastname"               varchar(64),
    "middle_name"            varchar(64),
    "email"                  varchar(64),
    "avatar"                 varchar(255),
    "enabled"                bool         NOT NULL DEFAULT true,
    "account_non_locked"     bool,
    "account_expires_at"     timestamp(6),
    "credentials_expires_at" timestamp(6),
    "created_by"             varchar(64),
    "created_date"           timestamp(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "last_modified_by"       varchar(64),
    "last_modified_date"     timestamp(6)
)
;
COMMENT
ON COLUMN "public"."users"."id" IS '主键';
COMMENT
ON COLUMN "public"."users"."username" IS '用户名';
COMMENT
ON COLUMN "public"."users"."password" IS '密码';
COMMENT
ON COLUMN "public"."users"."firstname" IS '名字';
COMMENT
ON COLUMN "public"."users"."lastname" IS '姓';
COMMENT
ON COLUMN "public"."users"."middle_name" IS '中间名';
COMMENT
ON COLUMN "public"."users"."email" IS '邮箱';
COMMENT
ON COLUMN "public"."users"."avatar" IS '头像';
COMMENT
ON COLUMN "public"."users"."enabled" IS '是否启用';
COMMENT
ON COLUMN "public"."users"."account_non_locked" IS '是否未锁定';
COMMENT
ON COLUMN "public"."users"."account_expires_at" IS '失效时间';
COMMENT
ON COLUMN "public"."users"."credentials_expires_at" IS '密码失效时间';
COMMENT
ON COLUMN "public"."users"."created_by" IS '创建者';
COMMENT
ON COLUMN "public"."users"."created_date" IS '创建时间';
COMMENT
ON COLUMN "public"."users"."last_modified_by" IS '最后修改者';
COMMENT
ON COLUMN "public"."users"."last_modified_date" IS '最后修改时间';
COMMENT
ON TABLE "public"."users" IS '用户表';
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
-- Table structure for oauth2_authorization
-- ----------------------------
DROP TABLE IF EXISTS "public"."oauth2_authorization";
CREATE TABLE "public"."oauth2_authorization"
(
    "id"                            varchar(100) PRIMARY KEY,
    "registered_client_id"          varchar(100) NOT NULL,
    "principal_name"                varchar(200) NOT NULL,
    "authorization_grant_type"      varchar(100) NOT NULL,
    "authorized_scopes"             varchar(1000) DEFAULT NULL::character varying,
    "attributes"                    text COLLATE "pg_catalog"."default",
    "state"                         varchar(500)  DEFAULT NULL::character varying,
    "authorization_code_value"      text COLLATE "pg_catalog"."default",
    "authorization_code_issued_at"  timestamp(6),
    "authorization_code_expires_at" timestamp(6),
    "authorization_code_metadata"   text COLLATE "pg_catalog"."default",
    "access_token_value"            text COLLATE "pg_catalog"."default",
    "access_token_issued_at"        timestamp(6),
    "access_token_expires_at"       timestamp(6),
    "access_token_metadata"         text COLLATE "pg_catalog"."default",
    "access_token_type"             varchar(100)  DEFAULT NULL::character varying,
    "access_token_scopes"           varchar(1000) DEFAULT NULL::character varying,
    "oidc_id_token_value"           text COLLATE "pg_catalog"."default",
    "oidc_id_token_issued_at"       timestamp(6),
    "oidc_id_token_expires_at"      timestamp(6),
    "oidc_id_token_metadata"        text COLLATE "pg_catalog"."default",
    "refresh_token_value"           text COLLATE "pg_catalog"."default",
    "refresh_token_issued_at"       timestamp(6),
    "refresh_token_expires_at"      timestamp(6),
    "refresh_token_metadata"        text COLLATE "pg_catalog"."default",
    "user_code_value"               text COLLATE "pg_catalog"."default",
    "user_code_issued_at"           timestamp(6),
    "user_code_expires_at"          timestamp(6),
    "user_code_metadata"            text COLLATE "pg_catalog"."default",
    "device_code_value"             text COLLATE "pg_catalog"."default",
    "device_code_issued_at"         timestamp(6),
    "device_code_expires_at"        timestamp(6),
    "device_code_metadata"          text
)
;
COMMENT
ON COLUMN "public"."oauth2_authorization"."id" IS '主键';
COMMENT
ON COLUMN "public"."oauth2_authorization"."registered_client_id" IS 'client id';
COMMENT
ON COLUMN "public"."oauth2_authorization"."principal_name" IS '认证账号';
COMMENT
ON COLUMN "public"."oauth2_authorization"."authorization_grant_type" IS '授权类型';
COMMENT
ON COLUMN "public"."oauth2_authorization"."attributes" IS '参数';
COMMENT
ON COLUMN "public"."oauth2_authorization"."state" IS '状态';
COMMENT
ON COLUMN "public"."oauth2_authorization"."authorization_code_value" IS 'authorization code';
COMMENT
ON COLUMN "public"."oauth2_authorization"."authorization_code_issued_at" IS 'authorization code生效时间';
COMMENT
ON COLUMN "public"."oauth2_authorization"."authorization_code_expires_at" IS 'authorization code失效时间';
COMMENT
ON COLUMN "public"."oauth2_authorization"."authorization_code_metadata" IS 'authorization code 元数据';
COMMENT
ON COLUMN "public"."oauth2_authorization"."access_token_value" IS 'access token';
COMMENT
ON COLUMN "public"."oauth2_authorization"."access_token_issued_at" IS 'access token 生效时间';
COMMENT
ON COLUMN "public"."oauth2_authorization"."access_token_expires_at" IS 'access_token 失效时间';
COMMENT
ON COLUMN "public"."oauth2_authorization"."access_token_metadata" IS 'access token元数据';
COMMENT
ON COLUMN "public"."oauth2_authorization"."access_token_type" IS 'access token 类型';
COMMENT
ON COLUMN "public"."oauth2_authorization"."access_token_scopes" IS 'access token 域';
COMMENT
ON COLUMN "public"."oauth2_authorization"."oidc_id_token_value" IS 'oidc token';
COMMENT
ON COLUMN "public"."oauth2_authorization"."oidc_id_token_issued_at" IS 'oidc token 生效时间';
COMMENT
ON COLUMN "public"."oauth2_authorization"."oidc_id_token_expires_at" IS 'oidc token 失效时间';
COMMENT
ON COLUMN "public"."oauth2_authorization"."oidc_id_token_metadata" IS 'oidc token 元数据';
COMMENT
ON COLUMN "public"."oauth2_authorization"."refresh_token_value" IS 'refresh token';
COMMENT
ON COLUMN "public"."oauth2_authorization"."refresh_token_issued_at" IS 'refresh token 生效时间';
COMMENT
ON COLUMN "public"."oauth2_authorization"."refresh_token_expires_at" IS 'refresh token 失效时间';
COMMENT
ON COLUMN "public"."oauth2_authorization"."refresh_token_metadata" IS 'refresh token 元数据';
COMMENT
ON TABLE "public"."oauth2_authorization" IS 'authorization 表';

-- ----------------------------
-- Table structure for oauth2_authorization_consent
-- ----------------------------
DROP TABLE IF EXISTS "public"."oauth2_authorization_consent";
CREATE TABLE "public"."oauth2_authorization_consent"
(
    "registered_client_id" varchar(100)  NOT NULL,
    "principal_name"       varchar(200)  NOT NULL,
    "authorities"          varchar(1000) NOT NULL
)
;
COMMENT
ON COLUMN "public"."oauth2_authorization_consent"."registered_client_id" IS '客户端id';
COMMENT
ON COLUMN "public"."oauth2_authorization_consent"."principal_name" IS '认证账号';
COMMENT
ON COLUMN "public"."oauth2_authorization_consent"."authorities" IS '权限';
COMMENT
ON TABLE "public"."oauth2_authorization_consent" IS 'consent 表';

-- ----------------------------
-- Table structure for oauth2_registered_client
-- ----------------------------
DROP TABLE IF EXISTS "public"."oauth2_registered_client";
CREATE TABLE "public"."oauth2_registered_client"
(
    "id"                            varchar(100) PRIMARY KEY,
    "client_id"                     varchar(100)  NOT NULL,
    "client_id_issued_at"           timestamp(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    "client_secret"                 varchar(200)           DEFAULT NULL::character varying,
    "client_secret_expires_at"      timestamp(6),
    "client_name"                   varchar(200)  NOT NULL,
    "client_authentication_methods" varchar(1000) NOT NULL,
    "authorization_grant_types"     varchar(1000) NOT NULL,
    "redirect_uris"                 varchar(1000)          DEFAULT NULL::character varying,
    "post_logout_redirect_uris"     varchar(1000)          DEFAULT NULL::character varying,
    "scopes"                        varchar(1000) NOT NULL,
    "client_settings"               varchar(2000) NOT NULL,
    "token_settings"                varchar(2000) NOT NULL
)
;
COMMENT
ON COLUMN "public"."oauth2_registered_client"."id" IS '主键';
COMMENT
ON COLUMN "public"."oauth2_registered_client"."client_id" IS 'ID';
COMMENT
ON COLUMN "public"."oauth2_registered_client"."client_id_issued_at" IS '生效时间';
COMMENT
ON COLUMN "public"."oauth2_registered_client"."client_secret" IS '密钥';
COMMENT
ON COLUMN "public"."oauth2_registered_client"."client_secret_expires_at" IS '密钥失效时间';
COMMENT
ON COLUMN "public"."oauth2_registered_client"."client_name" IS '名称';
COMMENT
ON COLUMN "public"."oauth2_registered_client"."client_authentication_methods" IS '认证方法';
COMMENT
ON COLUMN "public"."oauth2_registered_client"."authorization_grant_types" IS '授权方式';
COMMENT
ON COLUMN "public"."oauth2_registered_client"."redirect_uris" IS '跳转连接';
COMMENT
ON COLUMN "public"."oauth2_registered_client"."post_logout_redirect_uris" IS '后置退出跳转连接';
COMMENT
ON COLUMN "public"."oauth2_registered_client"."scopes" IS '作用域';
COMMENT
ON COLUMN "public"."oauth2_registered_client"."client_settings" IS '客户端设置';
COMMENT
ON COLUMN "public"."oauth2_registered_client"."token_settings" IS 'token 设置';
COMMENT
ON TABLE "public"."oauth2_registered_client" IS 'client 表';

INSERT INTO "public"."oauth2_registered_client" ("id", "client_id", "client_id_issued_at", "client_secret",
                                                 "client_secret_expires_at", "client_name",
                                                 "client_authentication_methods", "authorization_grant_types",
                                                 "redirect_uris", "post_logout_redirect_uris", "scopes",
                                                 "client_settings", "token_settings")
VALUES ('c4e1f359-6b10-47a7-bff3-2e952eb0c04e', 'web-client', '2025-02-08 11:41:08',
        '{bcrypt}$2a$10$ZIakhpE/4Unx0lpsUWu3fejops1oD8VQF1AMnEeKtiOGitN7n7Dh6', NULL, 'web-client',
        'client_secret_basic', 'refresh_token,authorization_code', 'http://127.0.0.1:8760/login/oauth2/code/web-client',
        'http://127.0.0.1:8760', 'openid,profile,offline_access',
        '{"@class":"java.util.Collections$UnmodifiableMap","settings.client.require-proof-key":false,"settings.client.require-authorization-consent":false}',
        '{"@class":"java.util.Collections$UnmodifiableMap","settings.token.reuse-refresh-tokens":true,"settings.token.x509-certificate-bound-access-tokens":false,"settings.token.id-token-signature-algorithm":["org.springframework.security.oauth2.jose.jws.SignatureAlgorithm","RS256"],"settings.token.access-token-time-to-live":["java.time.Duration",300.000000000],"settings.token.access-token-format":{"@class":"org.springframework.security.oauth2.server.authorization.settings.OAuth2TokenFormat","value":"self-contained"},"settings.token.refresh-token-time-to-live":["java.time.Duration",3600.000000000],"settings.token.authorization-code-time-to-live":["java.time.Duration",300.000000000],"settings.token.device-code-time-to-live":["java.time.Duration",300.000000000]}');
-- ----------------------------
-- Table structure for persistent_logins
-- ----------------------------
DROP TABLE IF EXISTS "public"."persistent_logins";
CREATE TABLE "public"."persistent_logins"
(
    "series"    varchar(64) PRIMARY KEY,
    "username"  varchar(64)  NOT NULL,
    "token"     varchar(64)  NOT NULL,
    "last_used" timestamp(6) NOT NULL
)
;
COMMENT
ON COLUMN "public"."persistent_logins"."username" IS '用户名';
COMMENT
ON COLUMN "public"."persistent_logins"."series" IS '系列';
COMMENT
ON COLUMN "public"."persistent_logins"."token" IS '令牌';
COMMENT
ON COLUMN "public"."persistent_logins"."last_used" IS '最后使用时间';
COMMENT
ON TABLE "public"."persistent_logins" IS '持久化登录表';


-- ----------------------------
-- Indexes structure for table authorities
-- ----------------------------
CREATE UNIQUE INDEX "ix_auth_username" ON "public"."authorities" USING btree (
    "username" "pg_catalog"."text_ops" ASC NULLS LAST,
    "authority" "pg_catalog"."text_ops" ASC NULLS LAST
    );


-- ----------------------------
-- Uniques structure for table roles
-- ----------------------------
ALTER TABLE "public"."roles"
    ADD CONSTRAINT "uk_roles_name" UNIQUE ("name");


-- ----------------------------
-- Uniques structure for table users
-- ----------------------------
ALTER TABLE "public"."users"
    ADD CONSTRAINT "users_username_key" UNIQUE ("username");


-- ----------------------------
-- Foreign Keys structure for table group_members
-- ----------------------------
ALTER TABLE "public"."group_members"
    ADD CONSTRAINT "fk_group_members_group_id" FOREIGN KEY ("group_id") REFERENCES "public"."groups" ("id") ON DELETE NO ACTION ON UPDATE NO ACTION;
ALTER TABLE "public"."group_members"
    ADD CONSTRAINT "fk_group_members_username" FOREIGN KEY ("username") REFERENCES "public"."users" ("username") ON DELETE NO ACTION ON UPDATE NO ACTION;

-- ----------------------------
-- Foreign Keys structure for table group_privilege_actions
-- ----------------------------
ALTER TABLE "public"."group_privilege_actions"
    ADD CONSTRAINT "fk_group_privilege_actions_id" FOREIGN KEY ("group_privilege_id") REFERENCES "public"."group_privileges" ("id") ON DELETE NO ACTION ON UPDATE NO ACTION;

-- ----------------------------
-- Foreign Keys structure for table group_privileges
-- ----------------------------
ALTER TABLE "public"."group_privileges"
    ADD CONSTRAINT "fk_group_privileges_group_id" FOREIGN KEY ("group_id") REFERENCES "public"."groups" ("id") ON DELETE NO ACTION ON UPDATE NO ACTION;
ALTER TABLE "public"."group_privileges"
    ADD CONSTRAINT "fk_group_privileges_privilege_id" FOREIGN KEY ("privilege_id") REFERENCES "public"."privileges" ("id") ON DELETE NO ACTION ON UPDATE NO ACTION;

-- ----------------------------
-- Foreign Keys structure for table group_roles
-- ----------------------------
ALTER TABLE "public"."group_roles"
    ADD CONSTRAINT "fk_group_roles_groups" FOREIGN KEY ("group_id") REFERENCES "public"."groups" ("id") ON DELETE NO ACTION ON UPDATE NO ACTION;
ALTER TABLE "public"."group_roles"
    ADD CONSTRAINT "fk_group_roles_roles" FOREIGN KEY ("role_id") REFERENCES "public"."roles" ("id") ON DELETE NO ACTION ON UPDATE NO ACTION;

-- ----------------------------
-- Foreign Keys structure for table privilege_actions
-- ----------------------------
ALTER TABLE "public"."privilege_actions"
    ADD CONSTRAINT "fk_privileges_action" FOREIGN KEY ("privilege_id") REFERENCES "public"."privileges" ("id") ON DELETE NO ACTION ON UPDATE NO ACTION;

-- ----------------------------
-- Foreign Keys structure for table role_members
-- ----------------------------
ALTER TABLE "public"."role_members"
    ADD CONSTRAINT "fk_role_members_roles" FOREIGN KEY ("role_id") REFERENCES "public"."roles" ("id") ON DELETE NO ACTION ON UPDATE NO ACTION;
ALTER TABLE "public"."role_members"
    ADD CONSTRAINT "fk_role_members_users" FOREIGN KEY ("username") REFERENCES "public"."users" ("username") ON DELETE NO ACTION ON UPDATE NO ACTION;

-- ----------------------------
-- Foreign Keys structure for table role_privilege_actions
-- ----------------------------
ALTER TABLE "public"."role_privilege_actions"
    ADD CONSTRAINT "fk_role_privilege_actions_id" FOREIGN KEY ("role_privilege_id") REFERENCES "public"."role_privileges" ("id") ON DELETE NO ACTION ON UPDATE NO ACTION;

-- ----------------------------
-- Foreign Keys structure for table role_privileges
-- ----------------------------
ALTER TABLE "public"."role_privileges"
    ADD CONSTRAINT "fk_role_privileges_privilege_id" FOREIGN KEY ("privilege_id") REFERENCES "public"."privileges" ("id") ON DELETE NO ACTION ON UPDATE NO ACTION;
ALTER TABLE "public"."role_privileges"
    ADD CONSTRAINT "fk_role_privileges_role_id" FOREIGN KEY ("role_id") REFERENCES "public"."roles" ("id") ON DELETE NO ACTION ON UPDATE NO ACTION;

-- ----------------------------
-- Foreign Keys structure for table user_privilege_actions
-- ----------------------------
ALTER TABLE "public"."user_privilege_actions"
    ADD CONSTRAINT "fk_user_privilege_actions_id" FOREIGN KEY ("user_privilege_id") REFERENCES "public"."user_privileges" ("id") ON DELETE NO ACTION ON UPDATE NO ACTION;

-- ----------------------------
-- Foreign Keys structure for table user_privileges
-- ----------------------------
ALTER TABLE "public"."user_privileges"
    ADD CONSTRAINT "fk_user_privileges_privilege_id" FOREIGN KEY ("privilege_id") REFERENCES "public"."privileges" ("id") ON DELETE NO ACTION ON UPDATE NO ACTION;
ALTER TABLE "public"."user_privileges"
    ADD CONSTRAINT "fk_user_privileges_username" FOREIGN KEY ("username") REFERENCES "public"."users" ("username") ON DELETE NO ACTION ON UPDATE NO ACTION;

-- ----------------------------
-- Primary Key structure for table oauth2_authorization_consent
-- ----------------------------
ALTER TABLE "public"."oauth2_authorization_consent"
    ADD CONSTRAINT "oauth2_authorization_consent_pkey" PRIMARY KEY ("registered_client_id", "principal_name");

