-- HiAuth 初始化脚本（PostgreSQL 16+）。执行后会重建下列表并清空原有数据。

BEGIN;

DROP TABLE IF EXISTS oauth2_authorization;
CREATE TABLE oauth2_authorization (
    id varchar(100) NOT NULL,
    registered_client_id varchar(100) NOT NULL,
    principal_name varchar(200) NOT NULL,
    authorization_grant_type varchar(100) NOT NULL,
    authorized_scopes varchar(1000),
    attributes text,
    state varchar(500),
    authorization_code_value text,
    authorization_code_issued_at timestamp(0),
    authorization_code_expires_at timestamp(0),
    authorization_code_metadata text,
    access_token_value text,
    access_token_issued_at timestamp(0),
    access_token_expires_at timestamp(0),
    access_token_metadata text,
    access_token_type varchar(100),
    access_token_scopes varchar(1000),
    oidc_id_token_value text,
    oidc_id_token_issued_at timestamp(0),
    oidc_id_token_expires_at timestamp(0),
    oidc_id_token_metadata text,
    refresh_token_value text,
    refresh_token_issued_at timestamp(0),
    refresh_token_expires_at timestamp(0),
    refresh_token_metadata text,
    user_code_value text,
    user_code_issued_at timestamp(0),
    user_code_expires_at timestamp(0),
    user_code_metadata text,
    device_code_value text,
    device_code_issued_at timestamp(0),
    device_code_expires_at timestamp(0),
    device_code_metadata text,
    CONSTRAINT oauth2_authorization_pkey PRIMARY KEY (id)
);

COMMENT ON TABLE oauth2_authorization IS 'oauth2认证';
COMMENT ON COLUMN oauth2_authorization.id IS '授权记录ID';
COMMENT ON COLUMN oauth2_authorization.registered_client_id IS '注册客户端记录ID（oauth2_registered_client.id）';
COMMENT ON COLUMN oauth2_authorization.principal_name IS '授权主体名称';
COMMENT ON COLUMN oauth2_authorization.authorization_grant_type IS '本次授权使用的授权类型';
COMMENT ON COLUMN oauth2_authorization.authorized_scopes IS '本次授权的权限范围';
COMMENT ON COLUMN oauth2_authorization.attributes IS '授权上下文属性';
COMMENT ON COLUMN oauth2_authorization.state IS '授权请求的 state 参数';
COMMENT ON COLUMN oauth2_authorization.authorization_code_value IS '授权码值';
COMMENT ON COLUMN oauth2_authorization.authorization_code_issued_at IS '授权码签发时间';
COMMENT ON COLUMN oauth2_authorization.authorization_code_expires_at IS '授权码过期时间';
COMMENT ON COLUMN oauth2_authorization.authorization_code_metadata IS '授权码元数据';
COMMENT ON COLUMN oauth2_authorization.access_token_value IS '访问令牌值';
COMMENT ON COLUMN oauth2_authorization.access_token_issued_at IS '访问令牌签发时间';
COMMENT ON COLUMN oauth2_authorization.access_token_expires_at IS '访问令牌过期时间';
COMMENT ON COLUMN oauth2_authorization.access_token_metadata IS '访问令牌元数据';
COMMENT ON COLUMN oauth2_authorization.access_token_type IS '访问令牌类型';
COMMENT ON COLUMN oauth2_authorization.access_token_scopes IS '访问令牌的权限范围';
COMMENT ON COLUMN oauth2_authorization.oidc_id_token_value IS 'OIDC 身份令牌值';
COMMENT ON COLUMN oauth2_authorization.oidc_id_token_issued_at IS 'OIDC 身份令牌签发时间';
COMMENT ON COLUMN oauth2_authorization.oidc_id_token_expires_at IS 'OIDC 身份令牌过期时间';
COMMENT ON COLUMN oauth2_authorization.oidc_id_token_metadata IS 'OIDC 身份令牌元数据';
COMMENT ON COLUMN oauth2_authorization.refresh_token_value IS '刷新令牌值';
COMMENT ON COLUMN oauth2_authorization.refresh_token_issued_at IS '刷新令牌签发时间';
COMMENT ON COLUMN oauth2_authorization.refresh_token_expires_at IS '刷新令牌过期时间';
COMMENT ON COLUMN oauth2_authorization.refresh_token_metadata IS '刷新令牌元数据';
COMMENT ON COLUMN oauth2_authorization.user_code_value IS '设备授权用户码值';
COMMENT ON COLUMN oauth2_authorization.user_code_issued_at IS '设备授权用户码签发时间';
COMMENT ON COLUMN oauth2_authorization.user_code_expires_at IS '设备授权用户码过期时间';
COMMENT ON COLUMN oauth2_authorization.user_code_metadata IS '设备授权用户码元数据';
COMMENT ON COLUMN oauth2_authorization.device_code_value IS '设备码值';
COMMENT ON COLUMN oauth2_authorization.device_code_issued_at IS '设备码签发时间';
COMMENT ON COLUMN oauth2_authorization.device_code_expires_at IS '设备码过期时间';
COMMENT ON COLUMN oauth2_authorization.device_code_metadata IS '设备码元数据';

DROP TABLE IF EXISTS oauth2_authorization_consent;
CREATE TABLE oauth2_authorization_consent (
    registered_client_id varchar(100) NOT NULL,
    principal_name varchar(200) NOT NULL,
    authorities varchar(1000) NOT NULL,
    CONSTRAINT oauth2_authorization_consent_pkey PRIMARY KEY (registered_client_id, principal_name)
);

COMMENT ON TABLE oauth2_authorization_consent IS 'oauth2认证授权';
COMMENT ON COLUMN oauth2_authorization_consent.registered_client_id IS '注册客户端记录ID（oauth2_registered_client.id）';
COMMENT ON COLUMN oauth2_authorization_consent.principal_name IS '授权主体名称';
COMMENT ON COLUMN oauth2_authorization_consent.authorities IS '授权主体同意授予客户端的权限';

DROP TABLE IF EXISTS oauth2_registered_client;
CREATE TABLE oauth2_registered_client (
    id varchar(100) NOT NULL,
    client_id varchar(100) NOT NULL,
    client_id_issued_at timestamp(0) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    client_secret varchar(200),
    client_secret_expires_at timestamp(0),
    client_name varchar(200) NOT NULL,
    client_authentication_methods varchar(1000) NOT NULL,
    authorization_grant_types varchar(1000) NOT NULL,
    redirect_uris varchar(1000),
    post_logout_redirect_uris varchar(1000),
    scopes varchar(1000) NOT NULL,
    client_settings varchar(2000) NOT NULL,
    token_settings varchar(2000) NOT NULL,
    app_id bigint NOT NULL,
    tid bigint NOT NULL,
    CONSTRAINT oauth2_registered_client_pkey PRIMARY KEY (id)
);

COMMENT ON TABLE oauth2_registered_client IS 'oauth2客户端';
COMMENT ON COLUMN oauth2_registered_client.id IS '注册客户端记录ID';
COMMENT ON COLUMN oauth2_registered_client.client_id IS '客户端标识（client_id）';
COMMENT ON COLUMN oauth2_registered_client.client_id_issued_at IS '客户端标识签发时间';
COMMENT ON COLUMN oauth2_registered_client.client_secret IS '客户端密钥';
COMMENT ON COLUMN oauth2_registered_client.client_secret_expires_at IS '客户端密钥过期时间';
COMMENT ON COLUMN oauth2_registered_client.client_name IS '客户端名称';
COMMENT ON COLUMN oauth2_registered_client.client_authentication_methods IS '允许的客户端认证方式';
COMMENT ON COLUMN oauth2_registered_client.authorization_grant_types IS '允许的授权类型';
COMMENT ON COLUMN oauth2_registered_client.redirect_uris IS '允许的授权回调地址';
COMMENT ON COLUMN oauth2_registered_client.post_logout_redirect_uris IS '允许的登出回调地址';
COMMENT ON COLUMN oauth2_registered_client.scopes IS '客户端可申请的权限范围';
COMMENT ON COLUMN oauth2_registered_client.client_settings IS '客户端配置';
COMMENT ON COLUMN oauth2_registered_client.token_settings IS '令牌配置';
COMMENT ON COLUMN oauth2_registered_client.app_id IS '应用id（自定义扩展字段）';
COMMENT ON COLUMN oauth2_registered_client.tid IS '租户id（自定义扩展字段）';

INSERT INTO oauth2_registered_client (
    id, client_id, client_id_issued_at, client_secret, client_secret_expires_at, client_name,
    client_authentication_methods, authorization_grant_types, redirect_uris,
    post_logout_redirect_uris, scopes, client_settings, token_settings, app_id, tid
) VALUES
    ('abcd-12', 'zhiyuan-admin', '2025-01-01 00:00:00', '{bcrypt}$2a$10$L/QEiqOTG3V8ktKMbBLR0..oaeGXHqAdT5aZ3tRdrMFqS87zCT.yu', NULL, '志远管理系统', 'client_secret_basic,client_secret_post', 'refresh_token,authorization_code,client_credentials,password', 'http://dcss-dev.vking.fun:31080/apisvc-admin/oauth2/token/redirect,http://127.0.0.1:9002/oauth2/token/redirect', 'http://127.0.0.1:8080/', 'openid,profile,user', '{"@class":"java.util.Collections$UnmodifiableMap","settings.client.require-authorization-consent":true,"settings.client.require-proof-key":false,"tid":"1","appId":"12"}', '{"@class":"java.util.Collections$UnmodifiableMap","settings.token.reuse-refresh-tokens":true,"settings.token.id-token-signature-algorithm":["org.springframework.security.oauth2.jose.jws.SignatureAlgorithm","RS256"],"settings.token.access-token-time-to-live":["java.time.Duration",36000],"settings.token.access-token-format":{"@class":"org.springframework.security.oauth2.server.authorization.settings.OAuth2TokenFormat","value":"self-contained"},"settings.token.refresh-token-time-to-live":["java.time.Duration",2592000],"settings.token.authorization-code-time-to-live":["java.time.Duration",600],"settings.token.device-code-time-to-live":["java.time.Duration",300]}', 10012, 10001),
    ('abcd-11', 'zhiyuan', '2025-01-01 00:00:00', '{bcrypt}$2a$10$L/QEiqOTG3V8ktKMbBLR0..oaeGXHqAdT5aZ3tRdrMFqS87zCT.yu', NULL, '志远业务系统', 'client_secret_basic,client_secret_post', 'refresh_token,authorization_code,client_credentials,password', 'http://dcss-dev.vking.fun:31080/apisvc-dcss/oauth2/token/redirect,http://127.0.0.1:9001/oauth2/token/redirect', 'http://127.0.0.1:8080/', 'openid,profile,user', '{"@class":"java.util.Collections$UnmodifiableMap","settings.client.require-authorization-consent":true,"settings.client.require-proof-key":false,"tid":"1","appId":"11"}', '{"@class":"java.util.Collections$UnmodifiableMap","settings.token.reuse-refresh-tokens":true,"settings.token.id-token-signature-algorithm":["org.springframework.security.oauth2.jose.jws.SignatureAlgorithm","RS256"],"settings.token.access-token-time-to-live":["java.time.Duration",36000],"settings.token.access-token-format":{"@class":"org.springframework.security.oauth2.server.authorization.settings.OAuth2TokenFormat","value":"self-contained"},"settings.token.refresh-token-time-to-live":["java.time.Duration",2592000],"settings.token.authorization-code-time-to-live":["java.time.Duration",600],"settings.token.device-code-time-to-live":["java.time.Duration",300]}', 10011, 10001),
    ('abcd-13', 'zhiyuan-oms', '2025-01-01 00:00:00', '{bcrypt}$2a$10$L/QEiqOTG3V8ktKMbBLR0..oaeGXHqAdT5aZ3tRdrMFqS87zCT.yu', NULL, '志远运营系统', 'client_secret_basic,client_secret_post', 'refresh_token,authorization_code,client_credentials,password', 'http://dcss-dev.vking.fun:31080/apisvc-oms/oauth2/token/redirect,http://127.0.0.1:4000/oauth2/token/redirect', 'http://127.0.0.1:8080/', 'openid,profile,user', '{"@class":"java.util.Collections$UnmodifiableMap","settings.client.require-authorization-consent":true,"settings.client.require-proof-key":false,"tid":"1","appId":"13"}', '{"@class":"java.util.Collections$UnmodifiableMap","settings.token.reuse-refresh-tokens":true,"settings.token.id-token-signature-algorithm":["org.springframework.security.oauth2.jose.jws.SignatureAlgorithm","RS256"],"settings.token.access-token-time-to-live":["java.time.Duration",36000],"settings.token.access-token-format":{"@class":"org.springframework.security.oauth2.server.authorization.settings.OAuth2TokenFormat","value":"self-contained"},"settings.token.refresh-token-time-to-live":["java.time.Duration",2592000],"settings.token.authorization-code-time-to-live":["java.time.Duration",600],"settings.token.device-code-time-to-live":["java.time.Duration",300]}', 10013, 10001),
    ('abcd-91', 'himall', '2025-01-01 00:00:00', '{bcrypt}$2a$10$L/QEiqOTG3V8ktKMbBLR0..oaeGXHqAdT5aZ3tRdrMFqS87zCT.yu', NULL, 'HIMALL', 'client_secret_basic,client_secret_post', 'refresh_token,authorization_code,client_credentials,password', 'http://himall.hiauth.com/login/oauth2/code/hiauth-code,http://127.0.0.1:9000/login/oauth2/code/hiauth-code,http://127.0.0.1:9000/oauth2/token/redirect,http://127.0.0.1:9000/home', 'http://127.0.0.1:8080/', 'openid,profile,user', '{"@class":"java.util.Collections$UnmodifiableMap","settings.client.require-authorization-consent":true,"settings.client.require-proof-key":false,"tid":"1","appId":"91"}', '{"@class":"java.util.Collections$UnmodifiableMap","settings.token.reuse-refresh-tokens":true,"settings.token.id-token-signature-algorithm":["org.springframework.security.oauth2.jose.jws.SignatureAlgorithm","RS256"],"settings.token.access-token-time-to-live":["java.time.Duration",36000],"settings.token.access-token-format":{"@class":"org.springframework.security.oauth2.server.authorization.settings.OAuth2TokenFormat","value":"self-contained"},"settings.token.refresh-token-time-to-live":["java.time.Duration",2592000],"settings.token.authorization-code-time-to-live":["java.time.Duration",600],"settings.token.device-code-time-to-live":["java.time.Duration",300]}', 10091, 10001);

-- 重建应用表前，先解除资源表对它的外键引用。
ALTER TABLE IF EXISTS t_resource DROP CONSTRAINT IF EXISTS fk_resource_app;

DROP TABLE IF EXISTS t_app;
CREATE TABLE t_app (
    id bigint PRIMARY KEY,
    tid bigint,
    name varchar(20) NOT NULL,
    icon varchar(200),
    home varchar(100),
    created_by bigint,
    updated_by bigint,
    created_at timestamptz(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamptz(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    remark varchar(200),
    extend jsonb
);

COMMENT ON TABLE t_app IS '应用';
COMMENT ON COLUMN t_app.id IS '主键';
COMMENT ON COLUMN t_app.tid IS '创建应用的租户ID';
COMMENT ON COLUMN t_app.name IS '名称';
COMMENT ON COLUMN t_app.icon IS '图标';
COMMENT ON COLUMN t_app.created_at IS '创建时间';
COMMENT ON COLUMN t_app.created_by IS '创建人（t_user.id）';
COMMENT ON COLUMN t_app.updated_at IS '更新时间';
COMMENT ON COLUMN t_app.updated_by IS '更新人（t_user.id）';
COMMENT ON COLUMN t_app.home IS '主页地址';
COMMENT ON COLUMN t_app.remark IS '说明';
COMMENT ON COLUMN t_app.extend IS '扩展字段';

INSERT INTO t_app (
    id, tid, name, icon, home, created_by, created_at, updated_at, remark, extend
) VALUES
    (10011, NULL, '志远业务系统', '/unpapi/image/7af4deea5db94394b46690c1f14f9a0d.jpg', NULL, 10001, '2025-01-01 00:00:00+08', '2025-01-01 00:00:00+08', '志远业务系统', NULL),
    (10012, NULL, '志远管理系统', '/unpapi/image/ded337a3c4064cff8f7e6a2d607aac2e.jpeg', NULL, 10001, '2025-01-01 00:00:00+08', '2025-01-01 00:00:00+08', '志远管理系统', NULL),
    (10013, NULL, '志远运营系统', '/unpapi/image/de58d213858240ce83681e8194e6ece3.jpeg', NULL, 10001, '2025-01-01 00:00:00+08', '2025-01-01 00:00:00+08', '志远运营系统', NULL),
    (10091, NULL, 'HiMall', '/unpapi/image/f91626c1876c4ff293056efda7fef04c.jpg', NULL, 10001, '2025-01-01 00:00:00+08', '2025-01-01 00:00:00+08', 'HiMall', NULL);

DROP TABLE IF EXISTS t_resource;
CREATE TABLE t_resource (
    id bigint PRIMARY KEY,
    tid bigint NOT NULL,
    app_id bigint NOT NULL,
    pid bigint,
    sort integer NOT NULL DEFAULT 0,
    name varchar(20) NOT NULL,
    type varchar(8) NOT NULL DEFAULT 'MENU'::character varying CHECK (type::text = ANY (ARRAY['MENU'::varchar::text, 'DP'::varchar::text])),
    permission varchar(100) NOT NULL,
    path varchar(100) NOT NULL DEFAULT '',
    api varchar(50),
    icon varchar(20),
    actions jsonb NOT NULL DEFAULT '[]'::jsonb,
    visible boolean NOT NULL DEFAULT true,
    created_at timestamptz(6) NOT NULL DEFAULT now(),
    updated_at timestamptz(6) NOT NULL DEFAULT now(),
    remark varchar(50),
    extend jsonb,
    CONSTRAINT uk_app_id_permission UNIQUE (app_id, permission),
    CONSTRAINT uk_resource_app_id UNIQUE (app_id, id),
    CONSTRAINT ck_resource_parent CHECK (pid <> id)
);

COMMENT ON TABLE t_resource IS '系统资源';
COMMENT ON COLUMN t_resource.id IS '主键';
COMMENT ON COLUMN t_resource.pid IS '父节点';
COMMENT ON COLUMN t_resource.app_id IS '所属应用 ID';
COMMENT ON COLUMN t_resource.tid IS '关联应用的租户 ID，0 表示平台';
COMMENT ON COLUMN t_resource.permission IS '应用内唯一权限编码';
COMMENT ON COLUMN t_resource.path IS '前端路由路径';
COMMENT ON COLUMN t_resource.name IS '名称';
COMMENT ON COLUMN t_resource.type IS 'MENU 菜单或页面，DP 动态权限';
COMMENT ON COLUMN t_resource.icon IS '图标标识';
COMMENT ON COLUMN t_resource.actions IS '操作定义列表，每项包含 name 和 code';
COMMENT ON COLUMN t_resource.visible IS '是否在导航显示';
COMMENT ON COLUMN t_resource.remark IS '备注';
COMMENT ON COLUMN t_resource.extend IS '扩展字段';
COMMENT ON COLUMN t_resource.sort IS '同级排序';
COMMENT ON COLUMN t_resource.api IS '接口地址';
COMMENT ON COLUMN t_resource.created_at IS '创建时间';
COMMENT ON COLUMN t_resource.updated_at IS '更新时间';
COMMENT ON CONSTRAINT uk_app_id_permission ON t_resource IS '资源编码唯一';

INSERT INTO t_resource (
    id, tid, app_id, pid, sort, name, type, permission, path, api, remark, extend
) VALUES
    (12110000, 0, 10012, NULL, 1, '系统管理', 'MENU', 'xtgl', '/xtgl', '/api/xtgl/*', NULL, NULL),
    (12120000, 0, 10012, NULL, 2, '日志管理', 'MENU', 'rzgl', '/rzgl', '/api/rzgl/*', NULL, NULL),
    (13140000, 0, 10013, NULL, 4, '系统配置', 'MENU', 'xtpz', '/xtpz', '/api/xtpz/*', NULL, NULL),
    (13130000, 0, 10013, NULL, 3, '硬件设备管理', 'MENU', 'yjsbgl', '/yjsbgl', '/api/yjsbgl/*', NULL, NULL),
    (13120000, 0, 10013, NULL, 2, '子系统管理', 'MENU', 'zxtgl', '/zxtgl', '/api/zxtgl/*', NULL, NULL),
    (13110000, 0, 10013, NULL, 1, ' 站所管理', 'MENU', 'zsgl', '/zsgl', '/api/zsgl/*', NULL, NULL);

CREATE INDEX idx_resource_app_parent ON t_resource (app_id, pid, sort);
CREATE INDEX idx_resource_tid ON t_resource (tid);

DROP TABLE IF EXISTS t_area;
CREATE TABLE t_area (
    id bigint PRIMARY KEY,
    type integer NOT NULL,
    code varchar(10) NOT NULL,
    p_code varchar(10),
    name varchar(50) NOT NULL,
    CONSTRAINT area_uk_code UNIQUE (code)
);

COMMENT ON TABLE t_area IS '行政区域';
COMMENT ON COLUMN t_area.id IS '主键';
COMMENT ON COLUMN t_area.type IS '类型：1-省，2-市，3-区';
COMMENT ON COLUMN t_area.code IS '区域编码';
COMMENT ON COLUMN t_area.p_code IS '父级区域编码';
COMMENT ON COLUMN t_area.name IS '区域名称';

INSERT INTO t_area (
    id, type, code, p_code, name
) VALUES
    (220000, 1, '220000', NULL, '吉林省'),
    (410000, 1, '410000', NULL, '河南省');

CREATE INDEX area_idx_p_code ON t_area (p_code);

DROP TABLE IF EXISTS t_tenant_config;
CREATE TABLE t_tenant_config (
    id bigint PRIMARY KEY,
    tid bigint NOT NULL,
    sort integer NOT NULL DEFAULT 0,
    code varchar(50) NOT NULL,
    value varchar(100) NOT NULL,
    created_at timestamptz(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT config_uk_tid_code UNIQUE (tid, code)
);

COMMENT ON TABLE t_tenant_config IS '配置';
COMMENT ON COLUMN t_tenant_config.id IS '主键';
COMMENT ON COLUMN t_tenant_config.tid IS '租户ID';
COMMENT ON COLUMN t_tenant_config.sort IS '排序';
COMMENT ON COLUMN t_tenant_config.code IS '编码';
COMMENT ON COLUMN t_tenant_config.value IS '值';
COMMENT ON COLUMN t_tenant_config.created_at IS '创建时间';

DROP TABLE IF EXISTS t_tenant;
CREATE TABLE t_tenant (
    id bigint PRIMARY KEY,
    name varchar(20) NOT NULL,
    icon varchar(200),
    code varchar(5) NOT NULL,
    app_count integer NOT NULL DEFAULT 0,
    org_count integer NOT NULL DEFAULT 1,
    user_count integer NOT NULL DEFAULT 1,
    created_by bigint,
    updated_by bigint,
    deleted_by bigint,
    created_at timestamptz(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamptz(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    deleted_at timestamptz(6),
    deleted boolean NOT NULL DEFAULT false,
    status varchar(20) NOT NULL DEFAULT 'TRIAL'::character varying,
    CONSTRAINT uk_tenant_code UNIQUE (code),
    CONSTRAINT ck_tenant_code_format CHECK (code COLLATE "C" ~ '^[A-Za-z0-9]{5}$')
);

COMMENT ON TABLE t_tenant IS '租户';
COMMENT ON COLUMN t_tenant.id IS '主键';
COMMENT ON COLUMN t_tenant.code IS '全局唯一租户编码';
COMMENT ON COLUMN t_tenant.name IS '名称';
COMMENT ON COLUMN t_tenant.status IS '租户状态';
COMMENT ON COLUMN t_tenant.created_by IS '创建人（t_user.id）';
COMMENT ON COLUMN t_tenant.updated_by IS '更新人（t_user.id）';
COMMENT ON COLUMN t_tenant.deleted_by IS '删除人（t_user.id）';
COMMENT ON COLUMN t_tenant.created_at IS '创建时间';
COMMENT ON COLUMN t_tenant.updated_at IS '更新时间';
COMMENT ON COLUMN t_tenant.deleted_at IS '删除时间';
COMMENT ON COLUMN t_tenant.deleted IS '是否已删除';
COMMENT ON COLUMN t_tenant.app_count IS '应用数';
COMMENT ON COLUMN t_tenant.org_count IS '组织数';
COMMENT ON COLUMN t_tenant.user_count IS '租户用户数';
COMMENT ON COLUMN t_tenant.icon IS '图标';

INSERT INTO t_tenant (
    id, name, icon, code, app_count, org_count, user_count, created_by, updated_by, deleted_by, created_at, updated_at, deleted_at, deleted, status
) VALUES
    (10002, '星途科技', 'https://foruda.gitee.com/avatar/1676910173490791781/395097_bestaone_1602213346.png', '00001', 0, 1, 1, NULL, NULL, NULL, '2025-01-01 00:00:00+08', '2025-01-01 00:00:00+08', NULL, 'f', 'ACTIVE'),
    (10003, '天辉智能', NULL, '00002', 0, 0, 0, NULL, NULL, NULL, '2025-01-01 00:00:00+08', '2025-01-01 00:00:00+08', NULL, 'f', 'ACTIVE'),
    (10001, '上海志远科技', 'https://foruda.gitee.com/avatar/1676910173490791781/395097_bestaone_1602213346.png', '00000', 0, 1, 1, NULL, NULL, NULL, '2025-01-01 00:00:00+08', '2025-01-01 00:00:00+08', NULL, 'f', 'ACTIVE');

DROP TABLE IF EXISTS t_tenant_app;
CREATE TABLE t_tenant_app (
    id bigint PRIMARY KEY,
    tid bigint NOT NULL,
    app_id bigint NOT NULL
);

COMMENT ON TABLE t_tenant_app IS '租户添加的应用';
COMMENT ON COLUMN t_tenant_app.id IS '主键';
COMMENT ON COLUMN t_tenant_app.tid IS '租户id';
COMMENT ON COLUMN t_tenant_app.app_id IS '应用id';

INSERT INTO t_tenant_app (
    id, tid, app_id
) VALUES
    (11, 10001, 10011),
    (12, 10001, 10012),
    (13, 10001, 10013),
    (91, 10001, 10091);

DROP TABLE IF EXISTS t_org_user;
CREATE TABLE t_org_user (
    id bigint PRIMARY KEY,
    user_id bigint NOT NULL,
    org_id bigint NOT NULL,
    is_primary boolean NOT NULL DEFAULT false,
    CONSTRAINT uk_org_user UNIQUE (user_id, org_id)
);
CREATE UNIQUE INDEX uk_org_user_primary ON t_org_user(user_id) WHERE is_primary;

COMMENT ON TABLE t_org_user IS '组织租户用户关系';
COMMENT ON COLUMN t_org_user.id IS '主键';
COMMENT ON COLUMN t_org_user.user_id IS '租户用户';
COMMENT ON COLUMN t_org_user.org_id IS '组织';

INSERT INTO t_org_user (
    id, user_id, org_id, is_primary
) VALUES
    (1, 10001, 10021, true),
    (2, 10002, 10021, true),
    (3, 10003, 10021, true),
    (4, 10004, 10021, true);

DROP TABLE IF EXISTS t_org;
CREATE TABLE t_org (
    id bigint PRIMARY KEY,
    tid bigint NOT NULL,
    pid bigint,
    sort integer NOT NULL DEFAULT 0,
    code varchar(20),
    name varchar(20) NOT NULL,
    created_by bigint,
    updated_by bigint,
    created_at timestamptz(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamptz(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    status integer NOT NULL DEFAULT 1,
    remark varchar(100),
    CONSTRAINT uk_org_tid_no UNIQUE (tid, code)
);

COMMENT ON TABLE t_org IS '组织';
COMMENT ON COLUMN t_org.id IS '主键';
COMMENT ON COLUMN t_org.tid IS '租户id';
COMMENT ON COLUMN t_org.pid IS '父组织';
COMMENT ON COLUMN t_org.sort IS '排序号';
COMMENT ON COLUMN t_org.code IS '组织编码';
COMMENT ON COLUMN t_org.name IS '组织名称';
COMMENT ON COLUMN t_org.created_by IS '创建人（t_user.id）';
COMMENT ON COLUMN t_org.updated_by IS '更新人（t_user.id）';
COMMENT ON COLUMN t_org.created_at IS '创建时间';
COMMENT ON COLUMN t_org.updated_at IS '更新时间';
COMMENT ON COLUMN t_org.status IS '状态，0：禁用，1：启用';
COMMENT ON COLUMN t_org.remark IS '备注';
COMMENT ON CONSTRAINT uk_org_tid_no ON t_org IS '企业内组织编号唯一';

INSERT INTO t_org (
    id, tid, pid, sort, code, name, created_by, updated_by, created_at, updated_at, status, remark
) VALUES
    (10002, 10001, 10001, 1, 'NO02', '华东分公司', NULL, NULL, '2024-12-01 00:00:00+08', '2024-12-01 00:00:00+08', 1, NULL),
    (10003, 10001, 10001, 1, 'NO03', '华北分公司', NULL, NULL, '2024-12-01 00:00:00+08', '2024-12-01 00:00:00+08', 1, NULL),
    (10021, 10001, 10002, 1, 'NO0201', '研发部', NULL, NULL, '2024-12-01 00:00:00+08', '2024-12-01 00:00:00+08', 1, NULL),
    (10022, 10001, 10002, 1, 'NO0202', '产品部', NULL, NULL, '2024-12-01 00:00:00+08', '2024-12-01 00:00:00+08', 1, NULL),
    (10001, 10001, NULL, 1, 'NO01', '上海志远科技', NULL, NULL, '2024-12-01 00:00:00+08', '2024-12-01 00:00:00+08', 1, NULL);

DROP TABLE IF EXISTS t_dict;
CREATE TABLE t_dict (
    id bigint PRIMARY KEY,
    tid bigint NOT NULL DEFAULT 0,
    pid bigint NOT NULL DEFAULT 0,
    sort integer NOT NULL DEFAULT 1,
    code varchar(50) NOT NULL,
    name varchar(100) NOT NULL,
    value varchar(50) NOT NULL,
    has_child boolean NOT NULL DEFAULT false,
    created_by bigint,
    updated_by bigint,
    updated_at timestamptz(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at timestamptz(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    enabled boolean NOT NULL DEFAULT false,
    CONSTRAINT uk_t_dict_code UNIQUE (tid, pid, code)
);

COMMENT ON TABLE t_dict IS '数据字典表';
COMMENT ON COLUMN t_dict.tid IS '租户ID';
COMMENT ON COLUMN t_dict.id IS '主键';
COMMENT ON COLUMN t_dict.code IS '编码';
COMMENT ON COLUMN t_dict.name IS '名称';
COMMENT ON COLUMN t_dict.pid IS '父节点ID';
COMMENT ON COLUMN t_dict.value IS '值';
COMMENT ON COLUMN t_dict.sort IS '排序字段';
COMMENT ON COLUMN t_dict.enabled IS '是否启用';
COMMENT ON COLUMN t_dict.created_at IS '创建时间';
COMMENT ON COLUMN t_dict.created_by IS '创建人（t_user.id）';
COMMENT ON COLUMN t_dict.updated_at IS '更新时间';
COMMENT ON COLUMN t_dict.updated_by IS '更新人（t_user.id）';
COMMENT ON COLUMN t_dict.has_child IS '是否有子节点';

INSERT INTO t_dict (
    id, tid, pid, sort, code, name, value, has_child, updated_at, created_at, enabled
) VALUES
    (10000000002, 10001, 0, 0, 'pilot_ability', '飞手能力', '10200', 'f', '2025-01-20 11:25:54+08', '2025-01-20 11:25:54+08', 't'),
    (10000000003, 10001, 0, 0, 'drone_license_type', '执照类型', '10300', 'f', '2025-01-20 11:25:54+08', '2025-01-20 11:25:54+08', 't'),
    (10000000004, 10001, 0, 0, 'drone_license_level', '执照等级', '10400', 'f', '2025-01-20 11:25:54+08', '2025-01-20 11:25:54+08', 't'),
    (10000000005, 10001, 0, 0, 'drone_license_model', '执照机型', '10500', 'f', '2025-01-20 11:25:54+08', '2025-01-20 11:25:54+08', 't'),
    (10000000006, 10001, 0, 0, 'uav_type', '无人机类别', '10600', 'f', '2025-01-20 11:25:54+08', '2025-01-20 11:25:54+08', 't');

DROP TABLE IF EXISTS t_user_role;
CREATE TABLE t_user_role (
    id bigint PRIMARY KEY,
    role_id bigint NOT NULL,
    user_id bigint NOT NULL,
    CONSTRAINT uk_user_role UNIQUE (role_id, user_id)
);

COMMENT ON TABLE t_user_role IS '租户用户角色关系';
COMMENT ON COLUMN t_user_role.id IS '主键';
COMMENT ON COLUMN t_user_role.role_id IS '角色';
COMMENT ON COLUMN t_user_role.user_id IS '租户用户';

INSERT INTO t_user_role (
    id, role_id, user_id
) VALUES
    (1, 10001, 10001),
    (2, 10002, 10002),
    (3, 10003, 10003),
    (4, 10004, 10004);

DROP TABLE IF EXISTS t_user;
CREATE TABLE t_user (
    id bigint PRIMARY KEY,
    tid bigint NOT NULL,
    account_id bigint NOT NULL,
    no varchar(10),
    name varchar(20) NOT NULL,
    email varchar(50),
    is_tenant_admin boolean NOT NULL DEFAULT false,
    last_entered_at timestamptz(6),
    created_by bigint,
    updated_by bigint,
    created_at timestamptz(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamptz(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    extend jsonb,
    CONSTRAINT uk_user_tid_account_id UNIQUE (tid, account_id)
);

COMMENT ON TABLE t_user IS '租户用户';
COMMENT ON COLUMN t_user.id IS '主键';
COMMENT ON COLUMN t_user.tid IS '租户ID';
COMMENT ON COLUMN t_user.account_id IS '账号ID';
COMMENT ON COLUMN t_user.no IS '租户用户号';
COMMENT ON COLUMN t_user.name IS '姓名';
COMMENT ON COLUMN t_user.email IS '邮箱';
COMMENT ON COLUMN t_user.created_by IS '创建人（t_user.id）';
COMMENT ON COLUMN t_user.updated_by IS '更新人（t_user.id）';
COMMENT ON COLUMN t_user.created_at IS '创建时间';
COMMENT ON COLUMN t_user.updated_at IS '更新时间';
COMMENT ON COLUMN t_user.is_tenant_admin IS '是否为租户管理员';
COMMENT ON COLUMN t_user.last_entered_at IS '最近进入租户时间';
COMMENT ON COLUMN t_user.extend IS '扩展字段';
COMMENT ON CONSTRAINT uk_user_tid_account_id ON t_user IS '租户内账号唯一';

INSERT INTO t_user (
    id, tid, account_id, no, name, email, is_tenant_admin, last_entered_at, created_by, updated_by, created_at, updated_at, extend
) VALUES
    (10002, 10001, 10012, 'E002', '业务员', 'yw@163.com', 't', NULL, NULL, NULL, '2025-01-01 00:00:00+08', '2025-01-01 00:00:00+08', NULL),
    (10003, 10001, 10013, 'E003', '运营', 'yy@163.com', 't', NULL, NULL, NULL, '2025-01-01 00:00:00+08', '2025-01-01 00:00:00+08', NULL),
    (10004, 10001, 10014, 'E004', '审计员', 'sj@163.com', 't', NULL, NULL, NULL, '2025-01-01 00:00:00+08', '2025-01-01 00:00:00+08', NULL),
    (10001, 10001, 10011, 'E001', '管理员', 'admin@163.com', 't', '2025-07-22 18:49:32+08', NULL, NULL, '2025-01-01 00:00:00+08', '2025-01-01 00:00:00+08', NULL);

DROP TABLE IF EXISTS t_file;
CREATE TABLE t_file (
    id bigint PRIMARY KEY,
    code varchar(50) NOT NULL,
    name varchar(50) NOT NULL,
    ext varchar(20) NOT NULL,
    data bytea,
    origin_name varchar(50) NOT NULL,
    created_at timestamptz(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_code UNIQUE (code)
);

COMMENT ON TABLE t_file IS '文件';
COMMENT ON COLUMN t_file.id IS '主键';
COMMENT ON COLUMN t_file.code IS '编码';
COMMENT ON COLUMN t_file.name IS '名称';
COMMENT ON COLUMN t_file.ext IS '扩展名';
COMMENT ON COLUMN t_file.data IS '数据';
COMMENT ON COLUMN t_file.origin_name IS '原始名称';
COMMENT ON COLUMN t_file.created_at IS '创建时间';

DROP TABLE IF EXISTS t_role;
CREATE TABLE t_role (
    id bigint PRIMARY KEY,
    tid bigint NOT NULL,
    name varchar(20) NOT NULL,
    created_by bigint,
    updated_by bigint,
    created_at timestamptz(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamptz(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    description varchar(200),
    enabled boolean NOT NULL DEFAULT true
);

COMMENT ON TABLE t_role IS '角色';
COMMENT ON COLUMN t_role.id IS '主键';
COMMENT ON COLUMN t_role.tid IS '租户ID';
COMMENT ON COLUMN t_role.name IS '名称';
COMMENT ON COLUMN t_role.description IS '备注';
COMMENT ON COLUMN t_role.created_by IS '创建人（t_user.id）';
COMMENT ON COLUMN t_role.updated_by IS '更新人（t_user.id）';
COMMENT ON COLUMN t_role.created_at IS '创建时间';
COMMENT ON COLUMN t_role.updated_at IS '更新时间';
COMMENT ON COLUMN t_role.enabled IS '是否可用';

INSERT INTO t_role (
    id, tid, name, created_by, updated_by, created_at, updated_at, description, enabled
) VALUES
    (10001, 10001, '企业管理员', NULL, NULL, '2025-01-01 00:00:00+08', '2025-01-01 00:00:00+08', '企业管理员', 't'),
    (10002, 10001, '业务员', NULL, NULL, '2025-01-01 00:00:00+08', '2025-01-01 00:00:00+08', '业务员', 't'),
    (10003, 10001, '运营', NULL, NULL, '2025-01-01 00:00:00+08', '2025-01-01 00:00:00+08', '运营', 't'),
    (10004, 10001, '审计员', NULL, NULL, '2025-01-01 00:00:00+08', '2025-01-01 00:00:00+08', '审计员', 't');

DROP TABLE IF EXISTS t_role_resource;
CREATE TABLE t_role_resource (
    id bigint PRIMARY KEY,
    tid bigint NOT NULL,
    role_id bigint NOT NULL,
    resource_id bigint NOT NULL,
    app_id bigint NOT NULL,
    actions jsonb NOT NULL DEFAULT '[]'::jsonb,
    CONSTRAINT uk_role_resource UNIQUE (role_id, resource_id)
);

COMMENT ON TABLE t_role_resource IS '角色和应用资源关系';
COMMENT ON COLUMN t_role_resource.id IS '主键';
COMMENT ON COLUMN t_role_resource.tid IS '租户';
COMMENT ON COLUMN t_role_resource.role_id IS '角色';
COMMENT ON COLUMN t_role_resource.resource_id IS '资源';
COMMENT ON COLUMN t_role_resource.app_id IS '应用id';
COMMENT ON COLUMN t_role_resource.actions IS '已授予的操作编码列表';
COMMENT ON CONSTRAINT uk_role_resource ON t_role_resource IS '角色与资源关系绑定唯一';

INSERT INTO t_role_resource (
    id, tid, role_id, resource_id, app_id
) VALUES
    (1856297430726119424, 10001, 10003, 10111512, 10011),
    (1856297430726119425, 10001, 10003, 10131800, 10011),
    (1856297430726119426, 10001, 10003, 10111513, 10011),
    (1856297430726119427, 10001, 10003, 10121311, 10011),
    (1856297430726119428, 10001, 10003, 10131100, 10011),
    (1856297430726119429, 10001, 10003, 10130000, 10011),
    (1856297430726119430, 10001, 10003, 10131600, 10011),
    (1856297430726119431, 10001, 10003, 10170000, 10011),
    (1856297430726119432, 10001, 10003, 10210000, 10011),
    (1856297430726119433, 10001, 10003, 10111511, 10011),
    (1856297430726119434, 10001, 10003, 10121111, 10011),
    (1856297430726119435, 10001, 10003, 10111700, 10011),
    (1856297430726119436, 10001, 10003, 10121300, 10011);

DROP TABLE IF EXISTS t_sys_log;
CREATE TABLE t_sys_log (
    id bigint PRIMARY KEY,
    tid bigint,
    actor varchar(20) NOT NULL,
    actor_ip varchar(20),
    actor_type integer NOT NULL,
    occurred_at timestamptz(6) NOT NULL,
    event_desc varchar(200) NOT NULL,
    created_at timestamptz(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    actor_account_id bigint,
    event_type varchar(20) NOT NULL,
    event_level integer NOT NULL DEFAULT 1,
    event_result varchar(20) NOT NULL,
    source_sys varchar(20) NOT NULL,
    username varchar(20),
    actor_user_id bigint,
    source_module varchar(20) NOT NULL
);

COMMENT ON TABLE t_sys_log IS '系统日志';
COMMENT ON COLUMN t_sys_log.id IS '主键';
COMMENT ON COLUMN t_sys_log.actor IS '事件触发者';
COMMENT ON COLUMN t_sys_log.actor_ip IS '触发者ip';
COMMENT ON COLUMN t_sys_log.actor_type IS '触发者类型，1：系统，2：租户用户';
COMMENT ON COLUMN t_sys_log.occurred_at IS '事件产生时间';
COMMENT ON COLUMN t_sys_log.event_desc IS '事件描述';
COMMENT ON COLUMN t_sys_log.created_at IS '创建时间';
COMMENT ON COLUMN t_sys_log.actor_account_id IS '事件触发者账号ID';
COMMENT ON COLUMN t_sys_log.event_type IS '事件分类';
COMMENT ON COLUMN t_sys_log.event_level IS '事件等级';
COMMENT ON COLUMN t_sys_log.event_result IS '事件结果';
COMMENT ON COLUMN t_sys_log.source_sys IS '事件产生的系统';
COMMENT ON COLUMN t_sys_log.username IS '触发者的用户名';
COMMENT ON COLUMN t_sys_log.tid IS '租户id';
COMMENT ON COLUMN t_sys_log.actor_user_id IS '触发者租户用户id';
COMMENT ON COLUMN t_sys_log.source_module IS '事件产生的模块';

DROP TABLE IF EXISTS t_account;
CREATE TABLE t_account (
    id bigint PRIMARY KEY,
    name varchar(20) NOT NULL,
    gender integer NOT NULL DEFAULT 0,
    avatar_url varchar(200),
    phone_num varchar(20),
    username varchar(20) NOT NULL,
    pwd varchar(200) NOT NULL,
    registered_at timestamptz(6) NOT NULL,
    created_by bigint,
    updated_by bigint,
    created_at timestamptz(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at timestamptz(6) NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_sys_admin boolean NOT NULL DEFAULT false,
    wx_openid varchar(50),
    wx_unionid varchar(50),
    wxmp_openid varchar(50),
    last_login_ip varchar(45),
    last_login_at timestamptz(6),
    status integer NOT NULL DEFAULT 1,
    extend jsonb,
    CONSTRAINT uk_account_username UNIQUE (username),
    CONSTRAINT uk_account_phone_num UNIQUE (phone_num),
    CONSTRAINT uk_wx_unionid UNIQUE (wx_unionid),
    CONSTRAINT uk_wx_openid UNIQUE (wx_openid)
);

COMMENT ON TABLE t_account IS '用户';
COMMENT ON COLUMN t_account.id IS '主键';
COMMENT ON COLUMN t_account.name IS '名称';
COMMENT ON COLUMN t_account.gender IS '性别，0：未知，1：男，2：女';
COMMENT ON COLUMN t_account.avatar_url IS '头像';
COMMENT ON COLUMN t_account.phone_num IS '手机号码';
COMMENT ON COLUMN t_account.username IS '用户名';
COMMENT ON COLUMN t_account.pwd IS '密码';
COMMENT ON COLUMN t_account.status IS '状态，0：禁用，1：启用';
COMMENT ON COLUMN t_account.registered_at IS '注册时间';
COMMENT ON COLUMN t_account.last_login_at IS '最后登录时间';
COMMENT ON COLUMN t_account.last_login_ip IS '最近登录 IP';
COMMENT ON COLUMN t_account.created_by IS '创建人（t_user.id）';
COMMENT ON COLUMN t_account.updated_by IS '更新人（t_user.id）';
COMMENT ON COLUMN t_account.created_at IS '创建时间';
COMMENT ON COLUMN t_account.updated_at IS '更新时间';
COMMENT ON COLUMN t_account.is_sys_admin IS '是否为系统管理员';
COMMENT ON COLUMN t_account.wx_openid IS '微信openid';
COMMENT ON COLUMN t_account.wx_unionid IS '微信unionid';
COMMENT ON COLUMN t_account.wxmp_openid IS '微信小程序openid';
COMMENT ON COLUMN t_account.extend IS '扩展字段';
COMMENT ON CONSTRAINT uk_account_username ON t_account IS '用户名唯一';
COMMENT ON CONSTRAINT uk_account_phone_num ON t_account IS '手机号唯一';
COMMENT ON CONSTRAINT uk_wx_unionid ON t_account IS '微信unionid';
COMMENT ON CONSTRAINT uk_wx_openid ON t_account IS '微信openid';

INSERT INTO t_account (
    id, name, gender, avatar_url, phone_num, username, pwd, registered_at, created_by, updated_by, created_at, updated_at, is_sys_admin, wx_openid, wx_unionid, wxmp_openid, last_login_at, status, extend
) VALUES
    (10014, '审计员', 0, '/unpapi/image/f0531da94c93447a9f7398dabba6474c.jpg', '13400000004', 'usersj', '{bcrypt}$2a$10$YtvFLcaEdnv4kWM62eHpm.8C2xm9CSLUzsN53JzenyxcroaqeblWy', '2025-01-01 00:00:00+08', NULL, NULL, '2025-01-01 00:00:00+08', '2025-01-01 00:00:00+08', 'f', NULL, NULL, NULL, '2025-01-01 00:00:00+08', 1, NULL),
    (10002, '系统管理员', 1, '/unpapi/image/090003179b164eeca6b7dae3bf619379.jpeg', '13488888888', 'admin', '{bcrypt}$2a$10$YtvFLcaEdnv4kWM62eHpm.8C2xm9CSLUzsN53JzenyxcroaqeblWy', '2025-01-01 00:00:00+08', NULL, NULL, '2025-01-01 00:00:00+08', '2025-01-01 00:00:00+08', 't', NULL, NULL, NULL, '2025-01-01 00:00:00+08', 1, NULL),
    (10001, '超级管理员', 1, '/unpapi/image/090003179b164eeca6b7dae3bf619379.jpeg', '13466666666', 'superadmin', '{bcrypt}$2a$10$YtvFLcaEdnv4kWM62eHpm.8C2xm9CSLUzsN53JzenyxcroaqeblWy', '2025-01-01 00:00:00+08', NULL, NULL, '2025-01-01 00:00:00+08', '2025-01-01 00:00:00+08', 't', NULL, NULL, NULL, '2025-01-01 00:00:00+08', 1, NULL),
    (10012, '业务员', 1, '/unpapi/image/23cc6f77dd9d490182be03ba393e672b.jpeg', '13400000002', 'useryw', '{bcrypt}$2a$10$YtvFLcaEdnv4kWM62eHpm.8C2xm9CSLUzsN53JzenyxcroaqeblWy', '2025-01-01 00:00:00+08', NULL, NULL, '2025-01-01 00:00:00+08', '2025-01-01 00:00:00+08', 'f', NULL, NULL, NULL, '2025-01-01 00:00:00+08', 1, NULL),
    (10011, '企业管理员', 1, '/unpapi/image/2c924149ddfe4bd181959ee9bede10c0.jpeg', '13400000001', 'corpadmin', '{bcrypt}$2a$10$YtvFLcaEdnv4kWM62eHpm.8C2xm9CSLUzsN53JzenyxcroaqeblWy', '2025-01-01 00:00:00+08', NULL, NULL, '2025-01-01 00:00:00+08', '2025-01-01 00:00:00+08', 'f', NULL, NULL, NULL, '2025-01-01 00:00:00+08', 1, NULL),
    (10013, '运营', 1, '/unpapi/image/23cc6f77dd9d490182be03ba393e672b.jpeg', '13400000003', 'useryy', '{bcrypt}$2a$10$YtvFLcaEdnv4kWM62eHpm.8C2xm9CSLUzsN53JzenyxcroaqeblWy', '2025-01-01 00:00:00+08', NULL, NULL, '2025-01-01 00:00:00+08', '2025-01-01 00:00:00+08', 'f', NULL, NULL, NULL, '2025-01-01 00:00:00+08', 1, NULL);

DROP TABLE IF EXISTS t_tenant_log;
CREATE TABLE t_tenant_log (
    id bigint PRIMARY KEY,
    tid bigint NOT NULL,
    operator varchar(100),
    opt_at timestamptz(6) NOT NULL,
    opt_ip varchar(64),
    opt_desc text NOT NULL,
    opt_type varchar(50) NOT NULL,
    source_sys varchar(100) NOT NULL,
    source_target text,
    source_api text,
    level integer NOT NULL DEFAULT 1,
    source_module varchar(20) NOT NULL,
    metadata jsonb
);

COMMENT ON TABLE t_tenant_log IS '租户操作日志';
COMMENT ON COLUMN t_tenant_log.id IS '日志ID';
COMMENT ON COLUMN t_tenant_log.tid IS '租户ID';
COMMENT ON COLUMN t_tenant_log.operator IS '操作人';
COMMENT ON COLUMN t_tenant_log.opt_at IS '操作时间';
COMMENT ON COLUMN t_tenant_log.opt_ip IS '操作来源IP地址';
COMMENT ON COLUMN t_tenant_log.opt_desc IS '操作描述';
COMMENT ON COLUMN t_tenant_log.opt_type IS '操作类型';
COMMENT ON COLUMN t_tenant_log.source_sys IS '来源系统';
COMMENT ON COLUMN t_tenant_log.source_target IS '来源页面或模块';
COMMENT ON COLUMN t_tenant_log.source_api IS '来源接口';
COMMENT ON COLUMN t_tenant_log.level IS '日志等级';
COMMENT ON COLUMN t_tenant_log.source_module IS '来源模块';
COMMENT ON COLUMN t_tenant_log.metadata IS '操作元数据';

COMMIT;
