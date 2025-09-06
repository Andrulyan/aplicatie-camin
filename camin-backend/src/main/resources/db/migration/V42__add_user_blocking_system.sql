-- V42__add_user_blocking_system.sql
-- Add user blocking/banning system for forum moderation

ALTER TABLE users 
ADD COLUMN is_banned TINYINT(1) NOT NULL DEFAULT 0,
ADD COLUMN banned_until DATETIME(6) NULL,
ADD COLUMN ban_reason TEXT NULL,
ADD COLUMN banned_by_admin_id BIGINT NULL,
ADD COLUMN banned_at DATETIME(6) NULL;

-- Add foreign key for the admin who banned the user
ALTER TABLE users 
ADD CONSTRAINT fk_users_banned_by_admin 
FOREIGN KEY (banned_by_admin_id) REFERENCES users(id) ON DELETE SET NULL;

-- Add index for efficient queries on banned users
CREATE INDEX idx_users_banned ON users(is_banned, banned_until);

-- Add index for efficient queries by banning admin
CREATE INDEX idx_users_banned_by_admin ON users(banned_by_admin_id);
