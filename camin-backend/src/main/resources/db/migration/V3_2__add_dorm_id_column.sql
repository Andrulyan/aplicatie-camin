-- V3_2__add_dorm_id_column.sql

SET @db := DATABASE();

-- Adaugă dorm_id doar dacă NU există
SET @c := (
  SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA=@db AND TABLE_NAME='rooms' AND COLUMN_NAME='dorm_id'
);
SET @ddl := IF(@c=0, 'ALTER TABLE rooms ADD COLUMN dorm_id BIGINT NULL', 'SELECT 1');
PREPARE s1 FROM @ddl; EXECUTE s1; DEALLOCATE PREPARE s1;

-- Index pe dorm_id doar dacă NU există
SET @ix := (
  SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS
  WHERE TABLE_SCHEMA=@db AND TABLE_NAME='rooms' AND INDEX_NAME='idx_rooms_dorm_id'
);
SET @ddl := IF(@ix=0, 'CREATE INDEX idx_rooms_dorm_id ON rooms(dorm_id)', 'SELECT 1');
PREPARE s2 FROM @ddl; EXECUTE s2; DEALLOCATE PREPARE s2;
