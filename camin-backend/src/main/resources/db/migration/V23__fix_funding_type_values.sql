-- V23__fix_funding_type_values.sql
-- Corectează valorile funding_type din 'buget', 'BUGET', 'BUGET' în 'BUDGET' și 'taxa' în 'TAXA' pentru a corespunde cu enum-ul

-- Actualizează toate valorile 'buget' în 'BUDGET'
UPDATE users SET funding_type = 'BUDGET' WHERE funding_type = 'buget';

-- Actualizează toate valorile 'BUGET' în 'BUDGET'
UPDATE users SET funding_type = 'BUDGET' WHERE funding_type = 'BUGET';

-- Actualizează toate valorile 'BUGET' în 'BUDGET'
UPDATE users SET funding_type = 'BUDGET' WHERE funding_type = 'BUGET';

-- Actualizează toate valorile 'taxa' în 'TAXA'
UPDATE users SET funding_type = 'TAXA' WHERE funding_type = 'taxa';

-- Verifică că toate valorile sunt corecte
SELECT DISTINCT funding_type FROM users;
