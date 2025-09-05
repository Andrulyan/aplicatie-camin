-- inlocuieste PAROLA_TARE si numele DB-ului tau
CREATE USER 'cursor_ro'@'localhost' IDENTIFIED BY 'parola9';
GRANT SELECT, SHOW VIEW ON camin_db.* TO 'cursor_ro'@'localhost';
FLUSH PRIVILEGES;
