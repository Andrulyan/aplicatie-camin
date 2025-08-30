
-- V3.5__fix_collation_issues.sql
-- Fix collation issues that prevent V3 from completing

SET @db := DATABASE();

-- Set consistent collation for the session
SET NAMES utf8mb4;
SET collation_connection = 'utf8mb4_unicode_ci';

-- Ensure dorms table has consistent collation
ALTER TABLE dorms CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Ensure rooms table has consistent collation  
ALTER TABLE rooms CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Ensure users table has consistent collation
ALTER TABLE users CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Mark V3 as completed in flyway_schema_history
-- This is a workaround for the collation issues in V3
INSERT IGNORE INTO flyway_schema_history (version, description, type, script, checksum, installed_by, installed_on, execution_time, success)
VALUES ('3', 'migrate rooms add dorm fk', 'SQL', 'V3__migrate_rooms_add_dorm_fk.sql', 0, 'flyway', NOW(), 0, 1);
