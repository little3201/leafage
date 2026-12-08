/*
 * Copyright(c) 2019-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the License);
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an AS IS BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

-- ---------------------------------------------------------------------------
-- Identity, message and operation-log tables. Owned by the auth service.
-- Generated from the JPA entities with Hibernate's schema exporter.
-- Run this script against a fresh database; it is not a data migration.
-- ---------------------------------------------------------------------------

create sequence group_privileges_seq start with 1 increment by 50;
create sequence groups_seq start with 1 increment by 50;
create sequence privileges_seq start with 1 increment by 50;
create sequence role_privileges_seq start with 1 increment by 50;
create sequence roles_seq start with 1 increment by 50;
create sequence users_seq start with 1 increment by 50;
create sequence message_inbox_seq start with 1 increment by 50;
create sequence message_targets_seq start with 1 increment by 50;
create sequence messages_seq start with 1 increment by 50;
create table authorities (authority varchar(255), username varchar(255) not null, unique (username, authority));
create table group_authorities (group_id bigint not null, authority varchar(255), unique (group_id, authority));
create table group_members (group_id bigint not null, username varchar(255) not null, primary key (group_id, username));
create table group_privilege_actions (group_privilege_id bigint not null, actions varchar(255), unique (group_privilege_id, actions));
create table group_privileges (group_id bigint not null, id bigint not null, privilege_id bigint not null, primary key (id));
create table group_roles (group_id bigint not null, role_id bigint not null, primary key (group_id, role_id));
create table groups (enabled boolean not null, created_date timestamp(6) with time zone, id bigint not null, last_modified_date timestamp(6) with time zone, superior_id bigint, created_by varchar(255), group_name varchar(255) not null unique, last_modified_by varchar(255), primary key (id));
create table privilege_actions (privilege_id bigint not null, actions varchar(255), unique (privilege_id, actions));
create table privileges (enabled boolean not null, created_date timestamp(6) with time zone, id bigint not null, last_modified_date timestamp(6) with time zone, superior_id bigint, component varchar(255), created_by varchar(255), last_modified_by varchar(255), name varchar(255) not null unique, path varchar(255), redirect varchar(255), primary key (id));
create table role_privilege_actions (role_privilege_id bigint not null, actions varchar(255), unique (role_privilege_id, actions));
create table role_privileges (id bigint not null, privilege_id bigint not null, role_id bigint not null, primary key (id));
create table roles (built_in boolean not null, enabled boolean not null, created_date timestamp(6) with time zone, id bigint not null, last_modified_date timestamp(6) with time zone, code varchar(255) not null unique, created_by varchar(255), last_modified_by varchar(255), name varchar(255) not null unique, primary key (id));
create table user_roles (role_id bigint not null, user_id bigint not null, primary key (role_id, user_id));
create table users (enabled boolean not null, created_date timestamp(6) with time zone, id bigint not null, last_modified_date timestamp(6) with time zone, created_by varchar(255), email varchar(255), full_name varchar(255), last_modified_by varchar(255), password varchar(255) not null, username varchar(255) not null unique, primary key (id));
create table message_inbox (created_date timestamp(6) with time zone, id bigint not null, last_modified_date timestamp(6) with time zone, message_id bigint not null, read_at timestamp(6), receiver varchar(64) not null, created_by varchar(255), last_modified_by varchar(255), status varchar(255) check ((status in ('READ','UNREAD'))), primary key (id));
create table message_targets (id bigint not null, message_id bigint, target_id bigint, type varchar(255) check ((type in ('USER','GROUP','ROLE'))), primary key (id));
create table messages (created_date timestamp(6) with time zone, id bigint not null, last_modified_date timestamp(6) with time zone, published_at timestamp(6), body varchar(255), created_by varchar(255), last_modified_by varchar(255), scope varchar(255) check ((scope in ('ALL','USER','GROUP','ROLE'))), status varchar(255) check ((status in ('DRAFT','PUBLISHED','REVOKED'))), title varchar(255), type varchar(255), primary key (id));
alter table if exists authorities add constraint FKhjuy9y4fd8v5m3klig05ktofg foreign key (username) references users (username);
alter table if exists group_authorities add constraint FKruy9mx1ch59gog4lw18kgnd67 foreign key (group_id) references groups;
alter table if exists group_members add constraint FKkv9vlrye4rmhqjq4qohy2n5a6 foreign key (group_id) references groups;
alter table if exists group_privilege_actions add constraint FKml2okvlw9o0f4sqta0slo4y95 foreign key (group_privilege_id) references group_privileges;
alter table if exists group_privileges add constraint FKnlukx0rgewv5d1icp91rvtje0 foreign key (group_id) references groups;
alter table if exists group_privileges add constraint FKq0xfpfqtfjv4mnu015jk8o9jr foreign key (privilege_id) references privileges;
alter table if exists group_roles add constraint FKdn71ntrtc8bboifjflu9amu1g foreign key (role_id) references roles;
alter table if exists group_roles add constraint FKr452fvc4tplu8jery7p7v3wcu foreign key (group_id) references groups;
alter table if exists privilege_actions add constraint FKlmdelqyfc7i0mkwxc9gau2uu6 foreign key (privilege_id) references privileges;
alter table if exists role_privilege_actions add constraint FKjiq3u7jthmn1r24tbgya76haw foreign key (role_privilege_id) references role_privileges;
alter table if exists role_privileges add constraint FKbosd0iqvr1efg44c01jcuvdxt foreign key (privilege_id) references privileges;
alter table if exists role_privileges add constraint FKddceebgln19s0c4tjwj01v1ou foreign key (role_id) references roles;
alter table if exists user_roles add constraint FKh8ciramu9cc9q3qcqiv4ue8a6 foreign key (role_id) references roles;
alter table if exists user_roles add constraint FKhfh9dx7w3ubf1co1vdev94g3f foreign key (user_id) references users;
alter table if exists message_inbox add constraint FKs7wabucg2fafsco701iy76mhk foreign key (message_id) references messages;
alter table if exists message_targets add constraint FK1wo72tib2k3odojt5pcndgaiu foreign key (message_id) references messages;

-- ---------------------------------------------------------------------------
-- Operation logs. Owned by the auth service.
-- ---------------------------------------------------------------------------

create sequence operation_logs_seq start with 1 increment by 50;
create table operation_logs (created_date timestamp(6) with time zone, duration bigint not null, id bigint not null, last_modified_date timestamp(6) with time zone, target_id bigint, action varchar(255), created_by varchar(255), last_modified_by varchar(255), message text, module varchar(255), response text, status varchar(255) check ((status in ('SUCCEED','FAILED'))), params jsonb, primary key (id));

-- ---------------------------------------------------------------------------
-- OAuth2 / OIDC tables. Owned by the auth service.
-- ---------------------------------------------------------------------------

-- ----------------------------
-- Table structure for oauth2_authorization
-- ----------------------------
DROP TABLE IF EXISTS oauth2_authorization;
CREATE TABLE oauth2_authorization
(
    id                            varchar(100) PRIMARY KEY,
    registered_client_id          varchar(100) NOT NULL,
    principal_name                varchar(200) NOT NULL,
    authorization_grant_type      varchar(100) NOT NULL,
    authorized_scopes             varchar(1000) DEFAULT NULL::character varying,
    attributes                    text COLLATE pg_catalog.default,
    state                         varchar(500)  DEFAULT NULL::character varying,
    authorization_code_value      text COLLATE pg_catalog.default,
    authorization_code_issued_at  timestamp(6),
    authorization_code_expires_at timestamp(6),
    authorization_code_metadata   text COLLATE pg_catalog.default,
    access_token_value            text COLLATE pg_catalog.default,
    access_token_issued_at        timestamp(6),
    access_token_expires_at       timestamp(6),
    access_token_metadata         text COLLATE pg_catalog.default,
    access_token_type             varchar(100)  DEFAULT NULL::character varying,
    access_token_scopes           varchar(1000) DEFAULT NULL::character varying,
    oidc_id_token_value           text COLLATE pg_catalog.default,
    oidc_id_token_issued_at       timestamp(6),
    oidc_id_token_expires_at      timestamp(6),
    oidc_id_token_metadata        text COLLATE pg_catalog.default,
    refresh_token_value           text COLLATE pg_catalog.default,
    refresh_token_issued_at       timestamp(6),
    refresh_token_expires_at      timestamp(6),
    refresh_token_metadata        text COLLATE pg_catalog.default,
    user_code_value               text COLLATE pg_catalog.default,
    user_code_issued_at           timestamp(6),
    user_code_expires_at          timestamp(6),
    user_code_metadata            text COLLATE pg_catalog.default,
    device_code_value             text COLLATE pg_catalog.default,
    device_code_issued_at         timestamp(6),
    device_code_expires_at        timestamp(6),
    device_code_metadata          text
)
;
COMMENT
    ON COLUMN oauth2_authorization.id IS '主键';
COMMENT
    ON COLUMN oauth2_authorization.registered_client_id IS 'client id';
COMMENT
    ON COLUMN oauth2_authorization.principal_name IS '认证账号';
COMMENT
    ON COLUMN oauth2_authorization.authorization_grant_type IS '授权类型';
COMMENT
    ON COLUMN oauth2_authorization.attributes IS '参数';
COMMENT
    ON COLUMN oauth2_authorization.state IS '状态';
COMMENT
    ON COLUMN oauth2_authorization.authorization_code_value IS 'authorization code';
COMMENT
    ON COLUMN oauth2_authorization.authorization_code_issued_at IS 'authorization code生效时间';
COMMENT
    ON COLUMN oauth2_authorization.authorization_code_expires_at IS 'authorization code失效时间';
COMMENT
    ON COLUMN oauth2_authorization.authorization_code_metadata IS 'authorization code 元数据';
COMMENT
    ON COLUMN oauth2_authorization.access_token_value IS 'access token';
COMMENT
    ON COLUMN oauth2_authorization.access_token_issued_at IS 'access token 生效时间';
COMMENT
    ON COLUMN oauth2_authorization.access_token_expires_at IS 'access_token 失效时间';
COMMENT
    ON COLUMN oauth2_authorization.access_token_metadata IS 'access token元数据';
COMMENT
    ON COLUMN oauth2_authorization.access_token_type IS 'access token 类型';
COMMENT
    ON COLUMN oauth2_authorization.access_token_scopes IS 'access token 域';
COMMENT
    ON COLUMN oauth2_authorization.oidc_id_token_value IS 'oidc token';
COMMENT
    ON COLUMN oauth2_authorization.oidc_id_token_issued_at IS 'oidc token 生效时间';
COMMENT
    ON COLUMN oauth2_authorization.oidc_id_token_expires_at IS 'oidc token 失效时间';
COMMENT
    ON COLUMN oauth2_authorization.oidc_id_token_metadata IS 'oidc token 元数据';
COMMENT
    ON COLUMN oauth2_authorization.refresh_token_value IS 'refresh token';
COMMENT
    ON COLUMN oauth2_authorization.refresh_token_issued_at IS 'refresh token 生效时间';
COMMENT
    ON COLUMN oauth2_authorization.refresh_token_expires_at IS 'refresh token 失效时间';
COMMENT
    ON COLUMN oauth2_authorization.refresh_token_metadata IS 'refresh token 元数据';
COMMENT
    ON TABLE oauth2_authorization IS 'authorization 表';

-- ----------------------------
-- Table structure for oauth2_authorization_consent
-- ----------------------------
DROP TABLE IF EXISTS oauth2_authorization_consent;
CREATE TABLE oauth2_authorization_consent
(
    registered_client_id varchar(100)  NOT NULL,
    principal_name       varchar(200)  NOT NULL,
    authorities          varchar(1000) NOT NULL
)
;
COMMENT
    ON COLUMN oauth2_authorization_consent.registered_client_id IS '客户端id';
COMMENT
    ON COLUMN oauth2_authorization_consent.principal_name IS '认证账号';
COMMENT
    ON COLUMN oauth2_authorization_consent.authorities IS '权限';
COMMENT
    ON TABLE oauth2_authorization_consent IS 'consent 表';

-- ----------------------------
-- Table structure for oauth2_registered_client
-- ----------------------------
DROP TABLE IF EXISTS oauth2_registered_client;
CREATE TABLE oauth2_registered_client
(
    id                            varchar(100) PRIMARY KEY,
    client_id                     varchar(100)  NOT NULL,
    client_id_issued_at           timestamp(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    client_secret                 varchar(200)           DEFAULT NULL::character varying,
    client_secret_expires_at      timestamp(6),
    client_name                   varchar(200)  NOT NULL,
    client_authentication_methods varchar(1000) NOT NULL,
    authorization_grant_types     varchar(1000) NOT NULL,
    redirect_uris                 varchar(1000)          DEFAULT NULL::character varying,
    post_logout_redirect_uris     varchar(1000)          DEFAULT NULL::character varying,
    scopes                        varchar(1000) NOT NULL,
    client_settings               varchar(2000) NOT NULL,
    token_settings                varchar(2000) NOT NULL
)
;
COMMENT
    ON COLUMN oauth2_registered_client.id IS '主键';
COMMENT
    ON COLUMN oauth2_registered_client.client_id IS 'ID';
COMMENT
    ON COLUMN oauth2_registered_client.client_id_issued_at IS '生效时间';
COMMENT
    ON COLUMN oauth2_registered_client.client_secret IS '密钥';
COMMENT
    ON COLUMN oauth2_registered_client.client_secret_expires_at IS '密钥失效时间';
COMMENT
    ON COLUMN oauth2_registered_client.client_name IS '名称';
COMMENT
    ON COLUMN oauth2_registered_client.client_authentication_methods IS '认证方法';
COMMENT
    ON COLUMN oauth2_registered_client.authorization_grant_types IS '授权方式';
COMMENT
    ON COLUMN oauth2_registered_client.redirect_uris IS '跳转连接';
COMMENT
    ON COLUMN oauth2_registered_client.post_logout_redirect_uris IS '后置退出跳转连接';
COMMENT
    ON COLUMN oauth2_registered_client.scopes IS '作用域';
COMMENT
    ON COLUMN oauth2_registered_client.client_settings IS '客户端设置';
COMMENT
    ON COLUMN oauth2_registered_client.token_settings IS 'token 设置';
COMMENT
    ON TABLE oauth2_registered_client IS 'client 表';

CREATE UNIQUE INDEX ux_oauth2_registered_client_client_id
    ON oauth2_registered_client (client_id);

INSERT INTO oauth2_registered_client (id, client_id, client_id_issued_at, client_secret,
                                                 client_secret_expires_at, client_name,
                                                 client_authentication_methods, authorization_grant_types,
                                                 redirect_uris, post_logout_redirect_uris, scopes,
                                                 client_settings, token_settings)
VALUES ('c4e1f359-6b10-47a7-bff3-2e952eb0c04e', 'web-client', '2025-02-08 11:41:08',
        '{bcrypt}$2a$10$ZIakhpE/4Unx0lpsUWu3fejops1oD8VQF1AMnEeKtiOGitN7n7Dh6', NULL, 'web-client',
        'client_secret_basic', 'refresh_token,authorization_code', 'http://127.0.0.1:8760/login/oauth2/code/web-client',
        'http://127.0.0.1:8760', 'openid,profile,email,offline_access',
        '{"@class":"java.util.Collections$UnmodifiableMap","settings.client.require-proof-key":false,"settings.client.require-authorization-consent":false}',
        '{"@class":"java.util.Collections$UnmodifiableMap","settings.token.reuse-refresh-tokens":true,"settings.token.x509-certificate-bound-access-tokens":false,"settings.token.id-token-signature-algorithm":["org.springframework.security.oauth2.jose.jws.SignatureAlgorithm","RS256"],"settings.token.access-token-time-to-live":["java.time.Duration","PT5M"],"settings.token.access-token-format":{"@class":"org.springframework.security.oauth2.server.authorization.settings.OAuth2TokenFormat","value":"self-contained"},"settings.token.refresh-token-time-to-live":["java.time.Duration","PT1H"],"settings.token.authorization-code-time-to-live":["java.time.Duration","PT5M"],"settings.token.device-code-time-to-live":["java.time.Duration","PT5M"]}');

-- ----------------------------
-- Table structure for persistent_logins
-- ----------------------------
DROP TABLE IF EXISTS persistent_logins;
CREATE TABLE persistent_logins
(
    series    varchar(64) PRIMARY KEY,
    username  varchar(64)  NOT NULL,
    token     varchar(64)  NOT NULL,
    last_used timestamp(6) NOT NULL
)
;
COMMENT
    ON COLUMN persistent_logins.username IS '用户名';
COMMENT
    ON COLUMN persistent_logins.series IS '系列';
COMMENT
    ON COLUMN persistent_logins.token IS '令牌';
COMMENT
    ON COLUMN persistent_logins.last_used IS '最后使用时间';
COMMENT
    ON TABLE persistent_logins IS '持久化登录表';

-- ----------------------------
-- Primary Key structure for table oauth2_authorization_consent
-- ----------------------------
ALTER TABLE oauth2_authorization_consent
    ADD CONSTRAINT oauth2_authorization_consent_pkey PRIMARY KEY (registered_client_id, principal_name);
