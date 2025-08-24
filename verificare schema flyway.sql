SELECT installed_rank, version, description, type, installed_by, installed_on,execution_time, success
FROM flyway_schema_history
ORDER BY installed_rank;