-- V44__make_assignment_batch_columns_nullable.sql
-- Make dorm_id and gender nullable in assignment_batches table to support "all dorms" and "all genders" batches

-- Remove NOT NULL constraints from dorm_id and gender columns
ALTER TABLE assignment_batches 
    MODIFY COLUMN dorm_id BIGINT NULL,
    MODIFY COLUMN gender ENUM('M', 'F') NULL;

-- Remove foreign key constraint and recreate it to allow NULL values
ALTER TABLE assignment_batches 
    DROP FOREIGN KEY assignment_batches_ibfk_1;

-- Recreate foreign key constraint that allows NULL values
ALTER TABLE assignment_batches 
    ADD CONSTRAINT fk_assignment_batches_dorm_id 
    FOREIGN KEY (dorm_id) REFERENCES dorms(id) ON DELETE RESTRICT;

-- Add comment to clarify the purpose of nullable columns
ALTER TABLE assignment_batches 
    COMMENT = 'Assignment batches for AI room allocation. dorm_id NULL = all dorms, gender NULL = all genders';
