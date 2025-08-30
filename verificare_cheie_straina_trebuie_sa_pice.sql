-- 5.1: insert cu dorm inexistent -> trebuie să dea EROARE
START TRANSACTION;
INSERT INTO rooms (dorm_id, number, capacity, beds_occupied, active)
VALUES (999999, 'TEST-FK', 2, 0, 1);
ROLLBACK;

-- 5.2: nu te lasă să ștergi un dorm folosit (RESTRICT)
-- alege un dorm care are camere:
SELECT d.id, d.name, COUNT(r.id) rooms_cnt
FROM dorms d JOIN rooms r ON r.dorm_id = d.id
GROUP BY d.id
ORDER BY rooms_cnt DESC
LIMIT 1;

-- apoi încearcă ștergerea (trebuie să EȘUEZE):
START TRANSACTION;
DELETE FROM dorms WHERE id = <id_de_mai_sus>;
ROLLBACK;
