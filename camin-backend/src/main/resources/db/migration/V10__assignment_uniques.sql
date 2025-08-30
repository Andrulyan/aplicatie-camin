-- V10__assignment_uniques.sql
-- Add a generated column to indicate active assignments
-- and a unique index to ensure one active assignment per student.
-- TEMPORARILY DISABLED - table room_assignments does not exist yet
-- ALTER TABLE room_assignments
--     ADD COLUMN is_active TINYINT(1) AS (IF(active=1 AND period_end IS NULL, 1, 0)) STORED;

-- unique index to ensure one active assignment per student
-- CREATE UNIQUE INDEX uq_student_one_active
--     ON room_assignments(student_id, is_active);
