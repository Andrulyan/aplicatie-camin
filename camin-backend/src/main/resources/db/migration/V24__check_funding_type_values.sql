-- V24__check_funding_type_values.sql
-- Verifică ce valori există în baza de date pentru funding_type

-- Afișează toate valorile unice din funding_type
SELECT DISTINCT funding_type FROM users;

-- Afișează câte înregistrări au fiecare valoare
SELECT funding_type, COUNT(*) as count FROM users GROUP BY funding_type;
