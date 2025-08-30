-- V13__users_add_gender_exemption.sql
-- Adaugă câmpurile gender, exemption și exemption_pct în tabela users

ALTER TABLE users ADD COLUMN gender ENUM('M','F') NOT NULL DEFAULT 'M';
ALTER TABLE users ADD COLUMN exemption VARCHAR(32) NOT NULL DEFAULT 'none';
ALTER TABLE users ADD COLUMN exemption_pct INT NOT NULL DEFAULT 0;

-- Adaugă index pentru gender dacă nu există
SET @db := DATABASE();
SET @exists := (
  SELECT COUNT(1) FROM INFORMATION_SCHEMA.STATISTICS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'users' AND INDEX_NAME = 'idx_users_gender'
);
SET @ddl := IF(@exists = 0, 'CREATE INDEX idx_users_gender ON users(gender)', 'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
