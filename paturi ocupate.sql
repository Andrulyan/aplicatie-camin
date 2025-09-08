SELECT r.id, r.number, d.name as dorm_name, r.capacity, r.beds_occupied, r.available_beds
FROM rooms r
JOIN dorms d ON r.dorm_id = d.id
WHERE r.beds_occupied > 0
ORDER BY d.name, r.number;