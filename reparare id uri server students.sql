SET FOREIGN_KEY_CHECKS=0;

TRUNCATE TABLE preference_profiles;
TRUNCATE TABLE housing_requests;

-- pastrezi adminul (id=1) si stergi restul
DELETE FROM users WHERE id > 1;

-- urmatorul user nou va primi id=2
ALTER TABLE users AUTO_INCREMENT = 2;

SET FOREIGN_KEY_CHECKS=1;
