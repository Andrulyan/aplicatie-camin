SELECT u.id, u.email
FROM users u
LEFT JOIN preference_profiles p ON p.student_id = u.id
WHERE u.role = 'STUDENT' AND p.student_id IS NULL
ORDER BY u.id
LIMIT 2502;
