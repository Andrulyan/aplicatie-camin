 SELECT u.full_name, u.email, pp.cleanliness, pp.sociability, pp.smoker
   FROM users u 
   JOIN preference_profiles pp ON u.id = pp.student_id
   WHERE u.role = 'STUDENT'
   ORDER BY u.full_name;