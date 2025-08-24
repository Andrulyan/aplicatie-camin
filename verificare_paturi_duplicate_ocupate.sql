-- nu mai există camere fără cămin
SELECT COUNT(*) AS null_dorm_id FROM rooms WHERE dorm_id IS NULL;

-- tipuri valide (DOUBLE/QUAD sau NULL dacă nu folosești tipul)
SELECT DISTINCT type FROM rooms;

-- paturi ocupate în interval
SELECT
  SUM(beds_occupied < 0)  AS negative_values,
  SUM(beds_occupied > capacity) AS over_capacity
FROM rooms;

-- duplicate (NU trebuie să existe)
SELECT dorm_id, number, COUNT(*) AS dupes
FROM rooms
GROUP BY dorm_id, number
HAVING COUNT(*) > 1;
