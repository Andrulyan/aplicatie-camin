SELECT hr.id, u.full_name, u.email, hr.status, hr.dorm_pref1, hr.dorm_pref2, hr.dorm_pref3
FROM housing_requests hr
JOIN users u ON hr.student_id = u.id
WHERE hr.status IN ('ASSIGNED', 'PROPOSED', 'SUBMITTED')
ORDER BY hr.updated_at DESC;