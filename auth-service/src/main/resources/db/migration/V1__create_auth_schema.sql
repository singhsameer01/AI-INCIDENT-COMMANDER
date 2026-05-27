-- =============================================================================
-- V1: Bootstrap the auth schema
-- =============================================================================

CREATE SCHEMA IF NOT EXISTS auth;

-- ---------------------------------------------------------------------------
-- users table
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS auth.users (
    id            UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    username      VARCHAR(255) UNIQUE NOT NULL,
    email         VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    roles         TEXT[]       NOT NULL DEFAULT '{}',
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_users_username ON auth.users (username);
CREATE INDEX IF NOT EXISTS idx_users_email    ON auth.users (email);

-- ---------------------------------------------------------------------------
-- user_roles table (JPA @ElementCollection target)
-- Mirrors the roles TEXT[] column for JPA compatibility while keeping the
-- native array column available for raw SQL / reporting queries.
-- ---------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS auth.user_roles (
    user_id UUID        NOT NULL REFERENCES auth.users (id) ON DELETE CASCADE,
    role    VARCHAR(64) NOT NULL,
    PRIMARY KEY (user_id, role)
);

-- ---------------------------------------------------------------------------
-- Seed data: default admin account
-- Password plain-text: changeme
-- BCrypt hash ($2a$10$...): generated with strength 10
-- ---------------------------------------------------------------------------
INSERT INTO auth.users (username, email, password_hash, roles)
VALUES (
    'admin',
    'admin@incident-commander.internal',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
    ARRAY['ROLE_ADMIN']
)
ON CONFLICT DO NOTHING;

-- Replicate seed roles into the JPA join table
INSERT INTO auth.user_roles (user_id, role)
SELECT u.id, 'ROLE_ADMIN'
FROM   auth.users u
WHERE  u.username = 'admin'
ON CONFLICT DO NOTHING;
