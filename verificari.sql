-- Verifică preferințele studenților pentru testare
   SELECT u.full_name, u.email, pp.cleanliness, pp.sociability, pp.smoker
   FROM users u 
   JOIN preference_profiles pp ON u.id = pp.student_id
   WHERE u.role = 'STUDENT'
   ORDER BY u.full_name;
   
   -- Verifică preferințele de cămin
   SELECT u.full_name, u.email, hr.dorm_pref1, hr.dorm_pref2, hr.dorm_pref3
   FROM users u 
   JOIN housing_requests hr ON u.id = hr.student_id
   WHERE u.role = 'STUDENT' AND hr.status = 'SUBMITTED'
   ORDER BY u.full_name;
   
   -- Verifică că nu există assignment-uri multiple
   SELECT student_id, COUNT(*) as assignment_count
   FROM room_assignments ra
   WHERE ra.to_date IS NULL OR ra.to_date > CURDATE()
   GROUP BY student_id
   HAVING assignment_count > 1;