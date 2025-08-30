SELECT
  d.id, d.name,
  d.total_rooms,
  COALESCE(SUM(CASE WHEN r.id IS NULL THEN 0 ELSE 1 END),0) AS calc_total_rooms,
  d.total_beds,
  COALESCE(SUM(COALESCE(r.capacity,0)),0) AS calc_total_beds,
  d.beds_occupied,
  COALESCE(SUM(COALESCE(r.beds_occupied,0)),0) AS calc_beds_occupied
FROM dorms d
LEFT JOIN rooms r ON r.dorm_id = d.id
GROUP BY d.id, d.name, d.total_rooms, d.total_beds, d.beds_occupied
ORDER BY d.name;
