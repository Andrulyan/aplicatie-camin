-- V39__add_room_name_column.sql
-- Add name column to rooms table for room autonaming functionality

SET @db := DATABASE();

-- Add name column if it doesn't exist
SET @column_exists := (
    SELECT COUNT(*) 
    FROM INFORMATION_SCHEMA.COLUMNS 
    WHERE TABLE_SCHEMA = @db 
    AND TABLE_NAME = 'rooms' 
    AND COLUMN_NAME = 'name'
);

SET @ddl := IF(@column_exists = 0,
    'ALTER TABLE rooms ADD COLUMN name VARCHAR(100) NULL COMMENT "Human-friendly room name (e.g. P3-2-205)"',
    'SELECT 1 -- Column already exists'
);

PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Add index on name column for faster searches (optional)
SET @index_exists := (
    SELECT COUNT(*) 
    FROM INFORMATION_SCHEMA.STATISTICS 
    WHERE TABLE_SCHEMA = @db 
    AND TABLE_NAME = 'rooms' 
    AND INDEX_NAME = 'idx_rooms_name'
);

SET @ddl := IF(@index_exists = 0,
    'CREATE INDEX idx_rooms_name ON rooms(name)',
    'SELECT 1 -- Index already exists'
);

PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
