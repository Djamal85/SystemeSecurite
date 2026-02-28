-- ============================================================
-- Base de donnees: sys_sec (PostgreSQL)
-- Projet: mvc-monolithic-security
-- ============================================================

-- 1) A executer une seule fois (depuis postgres):
-- CREATE DATABASE sys_sec;

-- 2) Se connecter a la base sys_sec puis executer ce script.

-- ------------------------------------------------------------
-- Table des utilisateurs applicatifs (Spring Security)
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS app_users (
    user_id BIGSERIAL PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(200) NOT NULL,
    authority VARCHAR(50) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE
);

-- Utilisateurs de demo.
-- Le prefixe {noop} est supporte par Spring Security DelegatingPasswordEncoder.
INSERT INTO app_users (username, password, authority, enabled)
VALUES
    ('admin', '{noop}DemoSecu@12345', 'admin', TRUE),
    ('user',  '{noop}DemoSecu@12345', 'read',  TRUE)
ON CONFLICT (username) DO NOTHING;

-- ------------------------------------------------------------
-- Table des messages de contact
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS contact_messages (
    contact_id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    mobile_num VARCHAR(10) NOT NULL,
    email VARCHAR(255) NOT NULL,
    subject VARCHAR(255) NOT NULL,
    message VARCHAR(1000) NOT NULL,
    status VARCHAR(255) NOT NULL DEFAULT 'NEW',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);
