-- Add unique constraint for room number per dorm
-- Check if index already exists before creating
SET @db := DATABASE();
SET @exists := (
  SELECT COUNT(1) FROM INFORMATION_SCHEMA.STATISTICS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'rooms' AND INDEX_NAME = 'uq_room_dorm_number'
);
SET @ddl := IF(@exists = 0, 'CREATE UNIQUE INDEX uq_room_dorm_number ON rooms(dorm_id, number)', 'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
