SELECT ra.id, u.full_name, u.email, r.number, d.name as dorm_name, ra.from_date
FROM room_assignments ra
JOIN users u ON ra.student_id = u.id
JOIN rooms r ON ra.room_id = r.id
JOIN dorms d ON r.dorm_id = d.id
WHERE ra.to_date IS NULL OR ra.to_date > CURDATE()
ORDER BY ra.created_at DESC;