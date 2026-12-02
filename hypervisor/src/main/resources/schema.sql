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
 */

-- ---------------------------------------------------------------------------
-- Business tables. Owned by the hypervisor service.
-- Generated from the JPA entities with Hibernate's schema exporter.
-- Identity and OAuth2 tables live in auth/src/main/resources/schema.sql.
-- Run this script against a fresh database; it is not a data migration.
-- ---------------------------------------------------------------------------

create sequence access_logs_seq start with 1 increment by 50;
create sequence archives_seq start with 1 increment by 50;
create sequence audit_logs_seq start with 1 increment by 50;
create sequence connections_seq start with 1 increment by 50;
create sequence fields_seq start with 1 increment by 50;
create sequence file_records_seq start with 1 increment by 50;
create sequence fragments_seq start with 1 increment by 50;
create sequence message_inbox_seq start with 1 increment by 50;
create sequence message_targets_seq start with 1 increment by 50;
create sequence messages_seq start with 1 increment by 50;
create sequence module_samples_seq start with 1 increment by 50;
create sequence modules_seq start with 1 increment by 50;
create sequence operation_logs_seq start with 1 increment by 50;
create sequence regions_seq start with 1 increment by 50;
create sequence reports_seq start with 1 increment by 50;
create sequence sample_fragments_seq start with 1 increment by 50;
create sequence samples_seq start with 1 increment by 50;
create sequence scheduler_logs_seq start with 1 increment by 50;
create sequence schedulers_seq start with 1 increment by 50;
create sequence scheme_modules_seq start with 1 increment by 50;
create sequence schemes_seq start with 1 increment by 50;
create sequence scripts_seq start with 1 increment by 50;
create sequence section_datas_seq start with 1 increment by 50;
create sequence section_fields_seq start with 1 increment by 50;
create sequence sections_seq start with 1 increment by 50;
create sequence templates_seq start with 1 increment by 50;
create table access_logs (status_code integer, created_date timestamp(6) with time zone, duration bigint, id bigint not null, last_modified_date timestamp(6) with time zone, target_id bigint, ip inet, created_by varchar(255), http_method varchar(255), last_modified_by varchar(255), url varchar(255), user_agent varchar(255), body jsonb, params jsonb, response jsonb, primary key (id));
create table archives (enabled boolean not null, version integer not null, created_date timestamp(6) with time zone, id bigint not null, last_modified_date timestamp(6) with time zone, schema_id bigint, body text, created_by varchar(255), last_modified_by varchar(255), owner varchar(255), title varchar(255), primary key (id));
create table audit_logs (created_date timestamp(6) with time zone, duration bigint, id bigint not null, last_modified_date timestamp(6) with time zone, target_id bigint, ip inet, action varchar(255), created_by varchar(255), last_modified_by varchar(255), module varchar(255), status varchar(255) check ((status in ('SUCCEED','FAILED'))), new_value jsonb, old_value jsonb, primary key (id));
create table connections (port integer, created_date timestamp(6) with time zone, id bigint not null, last_modified_date timestamp(6) with time zone, created_by varchar(255), database varchar(255), host varchar(255), last_modified_by varchar(255), params varchar(255), password varchar(255), type varchar(255) check ((type in ('POSTGRESQL','MYSQL'))), username varchar(255), primary key (id));
create table fields (editable boolean not null, is_unique boolean, length integer, nullable boolean not null, queryable boolean not null, sortable boolean not null, created_date timestamp(6) with time zone, id bigint not null, last_modified_date timestamp(6) with time zone, scheme_id bigint not null, created_by varchar(255), data_type varchar(255), field_type varchar(255), form_type varchar(255), last_modified_by varchar(255), name varchar(255), query_type varchar(255), table_name varchar(255) not null, ts_type varchar(255), primary key (id));
create table file_records (directory boolean not null, enabled boolean not null, created_date timestamp(6) with time zone, id bigint not null, last_modified_date timestamp(6) with time zone, size bigint, superior_id bigint, name varchar(50) not null unique, content_type varchar(255), created_by varchar(255), extension varchar(255), last_modified_by varchar(255), path varchar(255), primary key (id));
create table fragments (enabled boolean not null, version integer not null, created_date timestamp(6) with time zone, id bigint not null, last_modified_date timestamp(6) with time zone, body text, created_by varchar(255), imports text, language varchar(255) check ((language in ('JAVA','YML','XML','SQL','TS','TSX','JS','JSX','VUE','REACT'))), last_modified_by varchar(255), name varchar(255), primary key (id));
create table message_inbox (created_date timestamp(6) with time zone, id bigint not null, last_modified_date timestamp(6) with time zone, message_id bigint not null, read_at timestamp(6), receiver varchar(64) not null, created_by varchar(255), last_modified_by varchar(255), status varchar(255) check ((status in ('READ','UNREAD'))), primary key (id));
create table message_targets (id bigint not null, message_id bigint, target_id bigint, type varchar(255) check ((type in ('USER','GROUP','ROLE'))), primary key (id));
create table messages (created_date timestamp(6) with time zone, id bigint not null, last_modified_date timestamp(6) with time zone, published_at timestamp(6), body varchar(255), created_by varchar(255), last_modified_by varchar(255), scope varchar(255) check ((scope in ('ALL','USER','GROUP','ROLE'))), status varchar(255) check ((status in ('DRAFT','PUBLISHED','REVOKED'))), title varchar(255), type varchar(255), primary key (id));
create table module_samples (id bigint not null, module_id bigint, sample_id bigint, primary key (id));
create table modules (enabled boolean not null, version integer not null, created_date timestamp(6) with time zone, id bigint not null, last_modified_date timestamp(6) with time zone, created_by varchar(255), last_modified_by varchar(255), name varchar(255), primary key (id));
create table operation_logs (created_date timestamp(6) with time zone, duration bigint not null, id bigint not null, last_modified_date timestamp(6) with time zone, target_id bigint, action varchar(255), created_by varchar(255), last_modified_by varchar(255), message text, module varchar(255), response text, status varchar(255) check ((status in ('SUCCEED','FAILED'))), params jsonb, primary key (id));
create table regions (enabled boolean not null, created_date timestamp(6) with time zone, id bigint not null, last_modified_date timestamp(6) with time zone, superior_id bigint, name varchar(50) not null, area_code varchar(255), created_by varchar(255), last_modified_by varchar(255), postal_code varchar(255), primary key (id));
create table reports (enabled boolean not null, version integer not null, created_date timestamp(6) with time zone, id bigint not null, last_modified_date timestamp(6) with time zone, schema_id bigint, body text, created_by varchar(255), last_modified_by varchar(255), owner varchar(255), title varchar(255), primary key (id));
create table sample_fragments (fragment_id bigint, id bigint not null, sample_id bigint, primary key (id));
create table samples (enabled boolean not null, version integer not null, created_date timestamp(6) with time zone, id bigint not null, last_modified_date timestamp(6) with time zone, body text, created_by varchar(255), file_path varchar(255), language varchar(255) check ((language in ('JAVA','YML','XML','SQL','TS','TSX','JS','JSX','VUE','REACT'))), last_modified_by varchar(255), name varchar(255), type varchar(255) check ((type in ('SINGLE','COMBINE'))), primary key (id));
create table scheduler_logs (created_date timestamp(6) with time zone, duration bigint, id bigint not null, last_modified_date timestamp(6) with time zone, next_execute_time timestamp(6) with time zone, start_time timestamp(6) with time zone, created_by varchar(255), last_modified_by varchar(255), name varchar(255), record text, status varchar(255) check ((status in ('PENDING','RUNNING','SUCCEED','FAILED','CANCELED'))), primary key (id));
create table schedulers (enabled boolean not null, created_date timestamp(6) with time zone, id bigint not null, last_execute_time timestamp(6) with time zone, last_modified_date timestamp(6) with time zone, next_execute_time timestamp(6) with time zone, created_by varchar(255), cron_expression varchar(255), last_modified_by varchar(255), name varchar(255), record text, status varchar(255) check ((status in ('PENDING','RUNNING','SUCCEED','FAILED','CANCELED'))), primary key (id));
create table scheme_modules (id bigint not null, module_id bigint, scheme_id bigint, table_name varchar(255), primary key (id));
create table scheme_tables (scheme_id bigint not null, tables varchar(255), unique (scheme_id, tables));
create table schemes (enabled boolean not null, connection_id bigint not null, created_date timestamp(6) with time zone, id bigint not null, last_modified_date timestamp(6) with time zone, created_by varchar(255), last_modified_by varchar(255), module varchar(255), package_name varchar(255) not null, scope varchar(255) check ((scope in ('ALL','PARTIAL'))), primary key (id));
create table scripts (enabled boolean not null, created_date timestamp(6) with time zone, id bigint not null, last_modified_date timestamp(6) with time zone, attachment varchar(255), body text, created_by varchar(255), last_modified_by varchar(255), name varchar(255), os varchar(255) check ((os in ('LINUX','WINDOWS','MACOS'))), version varchar(255), params jsonb, primary key (id));
create table section_datas (created_date timestamp(6) with time zone, id bigint not null, last_modified_date timestamp(6) with time zone, section_id bigint, created_by varchar(255), last_modified_by varchar(255), data jsonb, primary key (id));
create table section_fields (length integer, required boolean not null, created_date timestamp(6) with time zone, id bigint not null, last_modified_date timestamp(6) with time zone, section_id bigint, created_by varchar(255), field varchar(255), last_modified_by varchar(255), name varchar(255), type varchar(255) check ((type in ('STRING','NUMBER','BOOLEAN','DATE','DATETIME'))), primary key (id));
create table sections (enabled boolean not null, level integer, sequence integer, created_date timestamp(6) with time zone, id bigint not null, last_modified_date timestamp(6) with time zone, owner_id bigint, superior_id bigint, created_by varchar(255), last_modified_by varchar(255), name varchar(255), owner_type varchar(255) check ((owner_type in ('ARCHIVE','TEMPLATE','REPORT'))), body jsonb, primary key (id));
create table templates (enabled boolean not null, version integer not null, created_date timestamp(6) with time zone, id bigint not null, last_modified_date timestamp(6) with time zone, created_by varchar(255), last_modified_by varchar(255), name varchar(255), status varchar(255) check ((status in ('DRAFT','PUBLISHED','ARCHIVED'))), type varchar(255) check ((type in ('WORD','EXCEL'))), primary key (id));
alter table if exists message_inbox add constraint FKs7wabucg2fafsco701iy76mhk foreign key (message_id) references messages;
alter table if exists message_targets add constraint FK1wo72tib2k3odojt5pcndgaiu foreign key (message_id) references messages;
alter table if exists scheme_tables add constraint FKgjisamonsjf6e0ax11k083dh1 foreign key (scheme_id) references schemes;

-- ---------------------------------------------------------------------------
-- Optional data-scope tables (used by common-data-jpa when data.scope is on).
-- ---------------------------------------------------------------------------

create table data_permissions
(
    id            bigint primary key not null,
    resource      character varying(255) not null,
    subject_type  character varying(255) not null,
    subject_id    character varying(255) not null,
    default_scope character varying(255) not null,
    constraint uk_data_permissions_subject_resource unique (subject_type, subject_id, resource)
);
comment on table data_permissions is '数据权限策略表';
comment on column data_permissions.resource is '资源编码，例如users';
comment on column data_permissions.subject_type is '授权主体类型，例如ROLE_PRIVILEGE或GROUP_PRIVILEGE';
comment on column data_permissions.subject_id is '授权主体标识';
comment on column data_permissions.default_scope is '默认数据范围';

create table data_permission_action_scopes
(
    data_permission_id bigint                 not null,
    action             character varying(255) not null,
    scope_type         character varying(255) not null,
    primary key (data_permission_id, action),
    constraint fk_data_permission_action_scopes_permission foreign key (data_permission_id)
        references data_permissions (id)
);
comment on table data_permission_action_scopes is '数据权限动作范围覆盖表';

create table data_permission_subjects
(
    data_permission_id bigint                 not null,
    type               character varying(255) not null,
    id                 character varying(255) not null,
    primary key (data_permission_id, type, id),
    constraint fk_data_permission_subjects_permission foreign key (data_permission_id)
        references data_permissions (id)
);
comment on table data_permission_subjects is '自定义数据权限主体表';

create table resource_subjects
(
    id           bigint primary key not null,
    resource     character varying(255) not null,
    resource_id  bigint                 not null,
    subject_type character varying(255) not null,
    subject_id   character varying(255) not null,
    constraint uk_resource_subjects unique (resource, resource_id, subject_type, subject_id)
);
create index idx_resource_subjects_lookup
    on resource_subjects (resource, subject_type, subject_id, resource_id);
comment on table resource_subjects is '业务资源归属与共享主体表';
