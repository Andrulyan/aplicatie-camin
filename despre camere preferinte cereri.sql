-- câți studenți ai acum 1)
SELECT COUNT(*) FROM users WHERE role='STUDENT';

-- un eșantion  2)
SELECT id,email,full_name,role FROM users WHERE role='STUDENT' ORDER BY id DESC LIMIT 10;

-- există duplicat pe email? 3)
SELECT email, COUNT(*) c FROM users GROUP BY email HAVING c>1;

-- camere/dormuri existente 4,5) 
SELECT id,name, dorm_code FROM dorms;
SELECT id,dorm_id number FROM rooms ORDER BY id LIMIT 10;

-- cereri 6)
SELECT status, COUNT(*) FROM housing_requests GROUP BY status;

-- preferințe (câte există) 7)
SELECT COUNT(*) FROM preference_profiles;
