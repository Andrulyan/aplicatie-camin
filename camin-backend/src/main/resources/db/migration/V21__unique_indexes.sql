-- V21__unique_indexes.sql
-- Adaugă constrângeri unice pentru integritatea datelor

SET @db := DATABASE();

-- Constrângere unică pentru email-ul utilizatorilor (doar dacă nu există)
SET @exists := (
  SELECT COUNT(1) FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'users' AND CONSTRAINT_NAME = 'uq_users_email'
);
SET @ddl := IF(@exists = 0, 
  'ALTER TABLE users ADD CONSTRAINT uq_users_email UNIQUE (email)', 
  'SELECT 1'
);
PREPARE stmt1 FROM @ddl; EXECUTE stmt1; DEALLOCATE PREPARE stmt1;

-- Constrângere unică pentru numărul camerei per cămin (doar dacă nu există)
SET @exists := (
  SELECT COUNT(1) FROM INFORMATION_SCHEMA.STATISTICS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rooms' AND INDEX_NAME = 'uq_room_per_dorm'
);
SET @ddl := IF(@exists = 0, 
  'CREATE UNIQUE INDEX uq_room_per_dorm ON rooms(dorm_id, number)', 
  'SELECT 1'
);
PREPARE stmt2 FROM @ddl; EXECUTE stmt2; DEALLOCATE PREPARE stmt2;

-- Index pentru un student activ per cameră (doar dacă nu există)
SET @exists := (
  SELECT COUNT(1) FROM INFORMATION_SCHEMA.STATISTICS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'room_assignments' AND INDEX_NAME = 'idx_student_active_room'
);
SET @ddl := IF(@exists = 0, 
  'CREATE INDEX idx_student_active_room ON room_assignments(student_id, from_date)', 
  'SELECT 1'
);
PREPARE stmt3 FROM @ddl; EXECUTE stmt3; DEALLOCATE PREPARE stmt3;
