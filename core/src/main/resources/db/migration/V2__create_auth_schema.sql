-- V2__create_auth_schema.sql
-- Creates the user authentication and authorisation tables.
-- Password hashing is handled by BCrypt in the application layer;
-- the database stores only the resulting hash.

-- Roles table
CREATE SEQUENCE IF NOT EXISTS roles_id_seq START WITH 1 INCREMENT BY 10;

CREATE TABLE IF NOT EXISTS roles (
    id   BIGINT      NOT NULL DEFAULT nextval('roles_id_seq') PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

-- Seed built-in roles
INSERT INTO roles (name) VALUES ('ROLE_USER')     ON CONFLICT (name) DO NOTHING;
INSERT INTO roles (name) VALUES ('ROLE_ADMIN')    ON CONFLICT (name) DO NOTHING;
INSERT INTO roles (name) VALUES ('ROLE_REVIEWER') ON CONFLICT (name) DO NOTHING;

-- Application users table
CREATE SEQUENCE IF NOT EXISTS app_users_id_seq START WITH 1 INCREMENT BY 50;

CREATE TABLE IF NOT EXISTS app_users (
    id            BIGINT       NOT NULL DEFAULT nextval('app_users_id_seq') PRIMARY KEY,
    username      VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    email         VARCHAR(100) NOT NULL UNIQUE,
    full_name     VARCHAR(200),
    enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_by    VARCHAR(50)  NOT NULL DEFAULT 'system',
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_by    VARCHAR(50)  NOT NULL DEFAULT 'system'
);

-- User-to-role join table
CREATE TABLE IF NOT EXISTS user_roles (
    user_id BIGINT NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    role_id BIGINT NOT NULL REFERENCES roles(id)     ON DELETE CASCADE,
    PRIMARY KEY (user_id, role_id)
);

-- Index to speed up username lookups during authentication
CREATE INDEX IF NOT EXISTS idx_app_users_username ON app_users(username);
