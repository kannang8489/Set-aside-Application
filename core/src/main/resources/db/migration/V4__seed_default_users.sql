-- =============================================================================
-- V4__seed_default_users.sql
--
-- Seeds default system users so the application works immediately after
-- a fresh database setup without requiring manual user registration.
--
-- Credentials (BCrypt-hashed, cost factor 10):
--   admin    / admin123   → roles: ROLE_ADMIN, ROLE_USER
--   testuser / admin123   → roles: ROLE_USER
--
-- These are development/demo defaults only.
-- Change passwords via the application UI before going to production.
-- =============================================================================

-- Admin user  (password: admin123)
INSERT INTO app_users (username, password_hash, email, full_name, enabled)
VALUES (
    'admin',
    '$2a$10$DSINShf3mFrrXcPxuXuvze5NXsCMhH.Ta33kiz4luFmxBxM9LFcXC',
    'admin@setaside.local',
    'System Administrator',
    TRUE
)
ON CONFLICT (username) DO NOTHING;

-- Test member user  (password: admin123)
INSERT INTO app_users (username, password_hash, email, full_name, enabled)
VALUES (
    'testuser',
    '$2a$10$DSINShf3mFrrXcPxuXuvze5NXsCMhH.Ta33kiz4luFmxBxM9LFcXC',
    'testuser@setaside.local',
    'Test Member User',
    TRUE
)
ON CONFLICT (username) DO NOTHING;

-- Assign roles to admin  (ROLE_ADMIN + ROLE_USER)
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM   app_users u, roles r
WHERE  u.username = 'admin'
AND    r.name IN ('ROLE_ADMIN', 'ROLE_USER')
ON CONFLICT DO NOTHING;

-- Assign roles to testuser  (ROLE_USER only)
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM   app_users u, roles r
WHERE  u.username = 'testuser'
AND    r.name = 'ROLE_USER'
ON CONFLICT DO NOTHING;
