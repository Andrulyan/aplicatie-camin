USE camin_db;
-- vezi structura actuală, doar ca verificare
DESC users;

-- 1) Ne asigurăm că password_hash e NOT NULL (pare deja așa)
ALTER TABLE users MODIFY password_hash VARCHAR(255) NOT NULL;

-- 2) SCOATEM coloana veche "password" ca să nu mai încurce
ALTER TABLE users DROP COLUMN password;
