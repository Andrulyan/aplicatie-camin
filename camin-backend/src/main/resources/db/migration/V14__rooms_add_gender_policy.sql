-- V14__rooms_add_gender_policy.sql
-- Adaugă câmpul gender_policy în tabela rooms (doar dacă nu există)

SET @db := DATABASE();
SET @exists := (
  SELECT COUNT(1) FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rooms' AND COLUMN_NAME = 'gender_policy'
);

-- Adaugă coloana doar dacă nu există
SET @ddl := IF(@exists = 0, 
  'ALTER TABLE rooms ADD COLUMN gender_policy ENUM(''MALE'',''FEMALE'') NOT NULL DEFAULT ''MALE''', 
  'SELECT 1'
);
PREPARE stmt1 FROM @ddl; EXECUTE stmt1; DEALLOCATE PREPARE stmt1;

-- Adaugă index pentru gender_policy dacă nu există
SET @exists := (
  SELECT COUNT(1) FROM INFORMATION_SCHEMA.STATISTICS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rooms' AND INDEX_NAME = 'idx_rooms_gender_policy'
);
SET @ddl := IF(@exists = 0, 'CREATE INDEX idx_rooms_gender_policy ON rooms(gender_policy)', 'SELECT 1');
PREPARE stmt2 FROM @ddl; EXECUTE stmt2; DEALLOCATE PREPARE stmt2;
