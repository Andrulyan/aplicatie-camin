-- V28: Fix refresh_tokens table column names to match JPA naming

-- Drop the old table and recreate with correct naming
DROP TABLE IF EXISTS refresh_tokens;

CREATE TABLE refresh_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    token VARCHAR(255) NOT NULL UNIQUE,
    userEmail VARCHAR(255) NOT NULL,
    expiresAt TIMESTAMP NOT NULL,
    revoked BOOLEAN NOT NULL DEFAULT FALSE,
    createdAt TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    INDEX idx_token_revoked (token, revoked),
    INDEX idx_user_email (userEmail),
    INDEX idx_expires_at (expiresAt)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
