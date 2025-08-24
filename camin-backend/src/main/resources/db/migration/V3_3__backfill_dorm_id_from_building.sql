-- V3_3__backfill_dorm_id_from_building.sql

SET @db := DATABASE();

-- Dacă există coloana building în rooms, standardizează valorile (upper, fără spații și '-')
SET @building_exists := (
  SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
  WHERE TABLE_SCHEMA=@db AND TABLE_NAME='rooms' AND COLUMN_NAME='building'
);

-- Standardizează dorms.name (în caz că există forme diferite)
UPDATE dorms
SET name = REPLACE(REPLACE(UPPER(TRIM(name)),'-',''),' ','')
WHERE name IS NOT NULL;

-- Standardizează rooms.building doar dacă există coloana
SET @ddl := IF(@building_exists=1,
  'UPDATE rooms SET building = REPLACE(REPLACE(UPPER(TRIM(building)),'',''-'',''''),'' '','''') WHERE building IS NOT NULL',
  'SELECT 1'
);
PREPARE s1 FROM @ddl; EXECUTE s1; DEALLOCATE PREPARE s1;

-- Backfill dorm_id din (rooms.building) → (dorms.name), cu collation explicit
SET @ddl := IF(@building_exists=1,
  'UPDATE rooms r
     JOIN dorms d
       ON CONVERT(r.building USING utf8mb4) COLLATE utf8mb4_unicode_ci
        = CONVERT(d.name     USING utf8mb4) COLLATE utf8mb4_unicode_ci
   SET r.dorm_id = d.id
   WHERE r.dorm_id IS NULL AND r.building IS NOT NULL',
  'SELECT 1'
);
PREPARE s2 FROM @ddl; EXECUTE s2; DEALLOCATE PREPARE s2;
