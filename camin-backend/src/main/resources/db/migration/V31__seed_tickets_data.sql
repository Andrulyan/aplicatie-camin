-- V31__seed_tickets_data.sql
-- Seed data for tickets system

-- First, check if we have any students to create tickets for
-- Insert sample tickets only if students exist
SET @student_count = (SELECT COUNT(*) FROM users WHERE role = 'STUDENT');

-- Insert sample tickets only if we have students
INSERT INTO tickets (student_id, category, title, description, status, priority, created_at, updated_at, dorm_id, room_id)
SELECT 
    u.id,
    'MAINTENANCE',
    'Broken sink in bathroom',
    'The sink in the bathroom is leaking water constantly. It has been dripping for 3 days now and is causing water damage to the floor. Please send maintenance staff to fix this issue as soon as possible.',
    'OPEN',
    'HIGH',
    DATE_SUB(NOW(), INTERVAL 2 DAY),
    DATE_SUB(NOW(), INTERVAL 2 DAY),
    (SELECT id FROM dorms LIMIT 1),
    (SELECT id FROM rooms LIMIT 1)
FROM users u
WHERE u.role = 'STUDENT' 
  AND @student_count > 0
ORDER BY u.id
LIMIT 1;

INSERT INTO tickets (student_id, category, title, description, status, priority, created_at, updated_at)
SELECT 
    u.id,
    'CLEANING',
    'Dirty common area',
    'The common area on floor 3 has not been cleaned for several days. There is trash on the tables and the floor is dirty.',
    'IN_PROGRESS',
    'MEDIUM',
    DATE_SUB(NOW(), INTERVAL 5 DAY),
    DATE_SUB(NOW(), INTERVAL 1 DAY)
FROM users u
WHERE u.role = 'STUDENT' 
  AND @student_count > 1
  AND u.id != (SELECT MIN(id) FROM users WHERE role = 'STUDENT')
ORDER BY u.id
LIMIT 1;

INSERT INTO tickets (student_id, category, title, description, status, priority, created_at, updated_at, closed_at)
SELECT 
    u.id,
    'NOISE',
    'Loud music during study hours',
    'Students in room 205 are playing very loud music during the designated study hours (10 PM - 6 AM). This is disrupting sleep for other residents.',
    'RESOLVED',
    'MEDIUM',
    DATE_SUB(NOW(), INTERVAL 7 DAY),
    DATE_SUB(NOW(), INTERVAL 1 DAY),
    DATE_SUB(NOW(), INTERVAL 1 DAY)
FROM users u
WHERE u.role = 'STUDENT' 
  AND @student_count > 2
ORDER BY u.id
LIMIT 2, 1;

-- Continue with more tickets if we have enough students
INSERT INTO tickets (student_id, category, title, description, status, priority, created_at, updated_at)
SELECT 
    u.id,
    'SECURITY',
    'Broken lock on main entrance',
    'The electronic lock on the main entrance of the dormitory is not working properly. Sometimes it does not recognize the access card.',
    'OPEN',
    'URGENT',
    DATE_SUB(NOW(), INTERVAL 1 DAY),
    DATE_SUB(NOW(), INTERVAL 1 DAY)
FROM users u
WHERE u.role = 'STUDENT' 
  AND @student_count > 3
ORDER BY u.id
LIMIT 3, 1;

INSERT INTO tickets (student_id, category, title, description, status, priority, created_at, updated_at)
SELECT 
    u.id,
    'MAINTENANCE',
    'Heating not working',
    'The heating in room 301 is not working. The temperature is very low and making it uncomfortable to study and sleep.',
    'OPEN',
    'HIGH',
    DATE_SUB(NOW(), INTERVAL 3 DAY),
    DATE_SUB(NOW(), INTERVAL 3 DAY)
FROM users u
WHERE u.role = 'STUDENT' 
  AND @student_count > 4
ORDER BY u.id
LIMIT 4, 1;

INSERT INTO tickets (student_id, category, title, description, status, priority, created_at, updated_at, closed_at)
SELECT 
    u.id,
    'OTHER',
    'Lost access card',
    'I lost my dormitory access card yesterday. Could you please issue a new one? I have my student ID for verification.',
    'RESOLVED',
    'LOW',
    DATE_SUB(NOW(), INTERVAL 10 DAY),
    DATE_SUB(NOW(), INTERVAL 8 DAY),
    DATE_SUB(NOW(), INTERVAL 8 DAY)
FROM users u
WHERE u.role = 'STUDENT' 
  AND @student_count > 5
ORDER BY u.id
LIMIT 5, 1;

INSERT INTO tickets (student_id, category, title, description, status, priority, created_at, updated_at, closed_at)
SELECT 
    u.id,
    'CLEANING',
    'Bathroom needs deep cleaning',
    'The shared bathroom on our floor needs a thorough deep cleaning. There are stains and unpleasant odors.',
    'REJECTED',
    'MEDIUM',
    DATE_SUB(NOW(), INTERVAL 14 DAY),
    DATE_SUB(NOW(), INTERVAL 12 DAY),
    DATE_SUB(NOW(), INTERVAL 12 DAY)
FROM users u
WHERE u.role = 'STUDENT' 
  AND @student_count > 6
ORDER BY u.id
LIMIT 6, 1;

INSERT INTO tickets (student_id, category, title, description, status, priority, created_at, updated_at)
SELECT 
    u.id,
    'MAINTENANCE',
    'Internet connection problems',
    'The WiFi connection in our room is very slow and frequently disconnects. This is affecting our ability to attend online classes.',
    'IN_PROGRESS',
    'HIGH',
    DATE_SUB(NOW(), INTERVAL 4 DAY),
    DATE_SUB(NOW(), INTERVAL 2 DAY)
FROM users u
WHERE u.role = 'STUDENT' 
  AND @student_count > 7
ORDER BY u.id
LIMIT 7, 1;

-- Insert comments for tickets (only if tickets and users exist)
SET @ticket_count = (SELECT COUNT(*) FROM tickets);
SET @admin_count = (SELECT COUNT(*) FROM users WHERE role = 'ADMIN');

-- Comment from student on first ticket
INSERT INTO ticket_comments (ticket_id, author_id, message, created_at)
SELECT 
    t.id,
    t.student_id,
    'The water damage is getting worse. Please prioritize this repair.',
    DATE_SUB(NOW(), INTERVAL 1 DAY)
FROM tickets t
WHERE t.category = 'MAINTENANCE'
  AND @ticket_count > 0
ORDER BY t.created_at
LIMIT 1;

-- Comment from admin on first ticket
INSERT INTO ticket_comments (ticket_id, author_id, message, created_at)
SELECT 
    t.id,
    a.id,
    'Maintenance team has been notified. They will visit your room tomorrow morning.',
    DATE_SUB(NOW(), INTERVAL 12 HOUR)
FROM tickets t
CROSS JOIN users a
WHERE t.category = 'MAINTENANCE'
  AND a.role = 'ADMIN'
  AND @ticket_count > 0
  AND @admin_count > 0
ORDER BY t.created_at, a.id
LIMIT 1;

-- Comment from student on cleaning ticket
INSERT INTO ticket_comments (ticket_id, author_id, message, created_at)
SELECT 
    t.id,
    t.student_id,
    'Thank you for starting the cleaning. The area looks much better now.',
    DATE_SUB(NOW(), INTERVAL 6 HOUR)
FROM tickets t
WHERE t.category = 'CLEANING'
  AND t.status = 'IN_PROGRESS'
  AND @ticket_count > 0
ORDER BY t.created_at
LIMIT 1;

-- Comment from admin on resolved ticket
INSERT INTO ticket_comments (ticket_id, author_id, message, created_at)
SELECT 
    t.id,
    a.id,
    'Issue has been resolved. Spoke with the students and they agreed to keep music at reasonable volume.',
    COALESCE(t.closed_at, DATE_SUB(NOW(), INTERVAL 1 DAY))
FROM tickets t
CROSS JOIN users a
WHERE t.status = 'RESOLVED'
  AND a.role = 'ADMIN'
  AND @ticket_count > 0
  AND @admin_count > 0
ORDER BY t.created_at, a.id
LIMIT 1;

-- Insert dummy attachment (we'll create a placeholder entry)
-- Note: In real implementation, this would correspond to actual files on disk
INSERT INTO ticket_attachments (ticket_id, filename, content_type, size, storage_key, uploaded_at)
SELECT 
    t.id,
    'water_damage_photo.jpg',
    'image/jpeg',
    245760,
    CONCAT('tickets/', t.id, '/20240121_143022_a1b2c3d4_water_damage_photo.jpg'),
    DATE_SUB(NOW(), INTERVAL 1 DAY)
FROM tickets t
WHERE t.category = 'MAINTENANCE'
  AND @ticket_count > 0
ORDER BY t.created_at
LIMIT 1;
