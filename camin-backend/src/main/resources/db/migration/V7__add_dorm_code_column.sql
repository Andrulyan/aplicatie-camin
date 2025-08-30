-- Add dorm_code column to existing dorms table (idempotent)
SET @db := DATABASE();
SET @has_col := (
  SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA=@db AND TABLE_NAME='dorms' AND COLUMN_NAME='dorm_code'
);
SET @ddl := IF(@has_col=0, 'ALTER TABLE dorms ADD COLUMN dorm_code ENUM(''P3'',''P5'',''P6'',''P16'',''P22'') UNIQUE', 'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- Update existing dorms with default codes (you may want to customize these)
UPDATE dorms SET dorm_code = 'P3' WHERE name LIKE '%P3%' OR name LIKE '%3%';
UPDATE dorms SET dorm_code = 'P5' WHERE name LIKE '%P5%' OR name LIKE '%5%';
UPDATE dorms SET dorm_code = 'P6' WHERE name LIKE '%P6%' OR name LIKE '%6%';
UPDATE dorms SET dorm_code = 'P16' WHERE name LIKE '%P16%' OR name LIKE '%16%';
UPDATE dorms SET dorm_code = 'P22' WHERE name LIKE '%P22%' OR name LIKE '%22%';

-- Make dorm_code NOT NULL after populating (idempotent)
SET @has_col := (
  SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA=@db AND TABLE_NAME='dorms' AND COLUMN_NAME='dorm_code'
);
SET @ddl := IF(@has_col>0, 'ALTER TABLE dorms MODIFY COLUMN dorm_code ENUM(''P3'',''P5'',''P6'',''P16'',''P22'') NOT NULL', 'SELECT 1');
PREPARE stmt FROM @ddl; EXECUTE stmt; DEALLOCATE PREPARE stmt;
