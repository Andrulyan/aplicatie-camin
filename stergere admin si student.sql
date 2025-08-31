SET SQL_SAFE_UPDATES = 0;
DELETE FROM users WHERE role = 'ADMIN';
SET SQL_SAFE_UPDATES = 1;  -- Înapoi pe setările implicite