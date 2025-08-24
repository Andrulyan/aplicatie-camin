-- V3_4__enforce_fk_if_possible.sql

-- Asigură sesiunea pe utf8mb4/unicode (nu strică)
SET NAMES utf8mb4;
SET collation_connection='utf8mb4_unicode_ci';

SET @db := DATABASE();

-- 1) câte rânduri fără dorm_id
SET @nulls := 0;
SELECT COUNT(*) INTO @nulls FROM rooms WHERE dorm_id IS NULL;

-- 2) fă NOT NULL doar dacă nu mai sunt NULL-uri
SET @ddl := IF(@nulls=0,
  'ALTER TABLE rooms MODIFY COLUMN dorm_id BIGINT NOT NULL',
  'SELECT 1'
);
PREPARE s1 FROM @ddl; EXECUTE s1; DEALLOCATE PREPARE s1;

-- 3) verifică dacă există deja FK-ul, CU collation explicit pe comparația de schema
SET @fk := (
  SELECT COUNT(*)
  FROM INFORMATION_SCHEMA.REFERENTIAL_CONSTRAINTS
  WHERE
    CONVERT(CONSTRAINT_SCHEMA USING utf8mb4) COLLATE utf8mb4_unicode_ci =
    CONVERT(@db               USING utf8mb4) COLLATE utf8mb4_unicode_ci
    AND CONSTRAINT_NAME = 'fk_rooms_dorm'
);

-- 4) adaugă FK doar dacă nu există și nu mai sunt NULL-uri
SET @ddl := IF(@nulls=0 AND @fk=0,
  'ALTER TABLE rooms ADD CONSTRAINT fk_rooms_dorm FOREIGN KEY (dorm_id) REFERENCES dorms(id) ON DELETE RESTRICT',
  'SELECT 1'
);
PREPARE s2 FROM @ddl; EXECUTE s2; DEALLOCATE PREPARE s2;
