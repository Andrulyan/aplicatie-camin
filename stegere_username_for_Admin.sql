-- înlocuiește camin cu numele bazei tale, dacă e altul
USE camin_db;

-- vezi structura, doar pentru confirmare
DESC users;

-- elimină coloana care blochează inserția
ALTER TABLE users DROP COLUMN username;

desc users;