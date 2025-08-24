-- V2__create_dorms.sql  (MySQL compat + idempotent)

CREATE TABLE IF NOT EXISTS dorms (
                                     id                 BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                                     name               VARCHAR(100) NOT NULL,
    address            VARCHAR(255),
    has_shared_kitchen TINYINT(1) NOT NULL DEFAULT 0,
    active             TINYINT(1) NOT NULL DEFAULT 1,
    total_rooms        INT NOT NULL DEFAULT 0,
    total_beds         INT NOT NULL DEFAULT 0,
    beds_occupied      INT NOT NULL DEFAULT 0,
    created_at         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMP NULL DEFAULT NULL,
    UNIQUE KEY uk_dorms_name (name)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- idx_dorms_active
SET @db := DATABASE();
SET @exists := (
  SELECT COUNT(1) FROM INFORMATION_SCHEMA.STATISTICS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'dorms' AND INDEX_NAME = 'idx_dorms_active'
);
SET @ddl := IF(@exists = 0, 'CREATE INDEX idx_dorms_active ON dorms(active)', 'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- idx_dorms_updated_at
SET @exists2 := (
  SELECT COUNT(1) FROM INFORMATION_SCHEMA.STATISTICS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'dorms' AND INDEX_NAME = 'idx_dorms_updated_at'
);
SET @ddl2 := IF(@exists2 = 0, 'CREATE INDEX idx_dorms_updated_at ON dorms(updated_at)', 'SELECT 1');
PREPARE stmt2 FROM @ddl2; EXECUTE stmt2; DEALLOCATE PREPARE stmt2;
