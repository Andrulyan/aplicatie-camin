-- V25__fix_remaining_funding_type_values.sql
-- Corectează valorile rămase funding_type care nu au fost actualizate de V23

-- Actualizează toate valorile 'taxa' în 'TAXA' (pentru cazurile care nu au fost actualizate)
UPDATE users SET funding_type = 'TAXA' WHERE funding_type = 'taxa';

-- Verifică că toate valorile sunt corecte
SELECT DISTINCT funding_type FROM users;
SELECT funding_type, COUNT(*) as count FROM users GROUP BY funding_type;
