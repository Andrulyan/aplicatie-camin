SELECT version, success, script
FROM flyway_schema_history
ORDER BY installed_rank DESC
LIMIT 10;

SELECT COUNT(*) AS rooms_without_dorm FROM rooms WHERE dorm_id IS NULL;