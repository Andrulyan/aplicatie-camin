-- V6: drop dorms.gender_policy safely, avoid long metadata locks
SET @old_lwt := @@SESSION.lock_wait_timeout;
SET @old_inn := @@SESSION.innodb_lock_wait_timeout;
SET SESSION lock_wait_timeout = 10;          -- seconds (metadata locks)
SET SESSION innodb_lock_wait_timeout = 10;   -- seconds (row locks)

SET @db := DATABASE();

-- Drop column if present
SET @has_col := (
  SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA=@db AND TABLE_NAME='dorms' AND COLUMN_NAME='gender_policy'
);
SET @ddl := IF(@has_col>0, 'ALTER TABLE dorms DROP COLUMN gender_policy', 'SELECT 1');
PREPARE s FROM @ddl; EXECUTE s; DEALLOCATE PREPARE s;

-- Drop index if present (in case it exists as a separate index)
SET @has_idx := (
  SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS
  WHERE TABLE_SCHEMA=@db AND TABLE_NAME='dorms' AND INDEX_NAME='idx_dorms_gender_policy'
);
SET @ddl2 := IF(@has_idx>0, 'DROP INDEX idx_dorms_gender_policy ON dorms', 'SELECT 1');
PREPARE s2 FROM @ddl2; EXECUTE s2; DEALLOCATE PREPARE s2;

-- restore timeouts
SET SESSION lock_wait_timeout = @old_lwt;
SET SESSION innodb_lock_wait_timeout = @old_inn;
