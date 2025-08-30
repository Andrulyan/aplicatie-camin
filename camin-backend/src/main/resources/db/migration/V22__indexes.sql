-- V22__indexes.sql
-- Adaugă indexuri suplimentare pentru optimizarea performanței

SET @db := DATABASE();

-- Index pentru rooms(dorm_id, gender_policy) - doar dacă nu există
SET @exists := (
  SELECT COUNT(1) FROM INFORMATION_SCHEMA.STATISTICS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rooms' AND INDEX_NAME = 'idx_rooms_dorm_gender'
);
SET @ddl := IF(@exists = 0, 
  'CREATE INDEX idx_rooms_dorm_gender ON rooms(dorm_id, gender_policy)', 
  'SELECT 1'
);
PREPARE stmt1 FROM @ddl; EXECUTE stmt1; DEALLOCATE PREPARE stmt1;

-- Index pentru housing_requests(status, dorm_pref1) - doar dacă nu există
SET @exists := (
  SELECT COUNT(1) FROM INFORMATION_SCHEMA.STATISTICS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'housing_requests' AND INDEX_NAME = 'idx_housing_requests_status_dorm_pref1'
);
SET @ddl := IF(@exists = 0, 
  'CREATE INDEX idx_housing_requests_status_dorm_pref1 ON housing_requests(status, dorm_pref1)', 
  'SELECT 1'
);
PREPARE stmt2 FROM @ddl; EXECUTE stmt2; DEALLOCATE PREPARE stmt2;

-- Index pentru contracts(status, start_date) - doar dacă nu există
SET @exists := (
  SELECT COUNT(1) FROM INFORMATION_SCHEMA.STATISTICS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'contracts' AND INDEX_NAME = 'idx_contracts_status_start'
);
SET @ddl := IF(@exists = 0, 
  'CREATE INDEX idx_contracts_status_start ON contracts(status, start_date)', 
  'SELECT 1'
);
PREPARE stmt3 FROM @ddl; EXECUTE stmt3; DEALLOCATE PREPARE stmt3;

-- Index pentru payments(status, due_date) - doar dacă nu există
SET @exists := (
  SELECT COUNT(1) FROM INFORMATION_SCHEMA.STATISTICS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'payments' AND INDEX_NAME = 'idx_payments_status_due'
);
SET @ddl := IF(@exists = 0, 
  'CREATE INDEX idx_payments_status_due ON payments(status, due_date)', 
  'SELECT 1'
);
PREPARE stmt4 FROM @ddl; EXECUTE stmt4; DEALLOCATE PREPARE stmt4;

-- Index pentru room_assignments(student_id, from_date) - doar dacă nu există
SET @exists := (
  SELECT COUNT(1) FROM INFORMATION_SCHEMA.STATISTICS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'room_assignments' AND INDEX_NAME = 'idx_room_assignments_student_from'
);
SET @ddl := IF(@exists = 0, 
  'CREATE INDEX idx_room_assignments_student_from ON room_assignments(student_id, from_date)', 
  'SELECT 1'
);
PREPARE stmt5 FROM @ddl; EXECUTE stmt5; DEALLOCATE PREPARE stmt5;
