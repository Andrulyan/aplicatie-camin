-- SEED AI RECOMMENDATIONS - MINIMAL SQL PATCH
-- Based on A6.json analysis: Need preference_profiles for all students to make roommate recommendations work

USE camin_db;

-- 1. Ensure all students have preference profiles (critical gap from A6.json)
INSERT INTO preference_profiles (student_id, cleanliness, quiet_hours, smoker, ac_usage, sociability, bedtime,
                                weight_cleanliness, weight_quiet_hours, weight_smoker, weight_ac_usage, 
                                weight_sociability, weight_bedtime, created_at, updated_at)
SELECT 
    u.id as student_id,
    -- Randomized preferences for demonstration (1-5 scale)
    1 + FLOOR(RAND() * 5) as cleanliness,
    1 + FLOOR(RAND() * 5) as quiet_hours, 
    CASE WHEN RAND() > 0.7 THEN 1 ELSE 0 END as smoker,
    1 + FLOOR(RAND() * 5) as ac_usage,
    1 + FLOOR(RAND() * 5) as sociability,
    1 + FLOOR(RAND() * 5) as bedtime,
    -- Weights (importance of each preference)
    0.5 + RAND() * 0.5 as weight_cleanliness,
    0.5 + RAND() * 0.5 as weight_quiet_hours,
    0.8 + RAND() * 0.2 as weight_smoker, -- smoking mismatch should be highly weighted
    0.3 + RAND() * 0.4 as weight_ac_usage,
    0.4 + RAND() * 0.4 as weight_sociability,
    0.3 + RAND() * 0.4 as weight_bedtime,
    NOW() as created_at,
    NOW() as updated_at
FROM users u 
WHERE u.role = 'STUDENT' 
  AND NOT EXISTS (SELECT 1 FROM preference_profiles pp WHERE pp.student_id = u.id)
ON DUPLICATE KEY UPDATE 
    cleanliness = VALUES(cleanliness),
    updated_at = NOW();

-- 2. Ensure event signups exist for user vector generation (A6 analysis shows this is needed)
INSERT INTO event_signups (event_id, student_id, status, created_at)
SELECT 
    e.id as event_id,
    u.id as student_id,
    CASE 
        WHEN RAND() > 0.8 THEN 'GOING'
        WHEN RAND() > 0.5 THEN 'INTERESTED' 
        ELSE 'CANCELLED'
    END as status,
    DATE_SUB(NOW(), INTERVAL FLOOR(RAND() * 30) DAY) as created_at
FROM events e
CROSS JOIN (
    SELECT id FROM users WHERE role = 'STUDENT' ORDER BY RAND() LIMIT 20
) u
WHERE NOT EXISTS (
    SELECT 1 FROM event_signups es WHERE es.event_id = e.id AND es.student_id = u.id
)
AND RAND() > 0.7  -- Only 30% signup rate to keep it realistic
ON DUPLICATE KEY UPDATE 
    status = VALUES(status),
    created_at = VALUES(created_at);

-- 3. Ensure forum threads have tags (V34 should handle this, but double-check)
UPDATE forum_threads 
SET tags = CASE 
    WHEN title LIKE '%gaming%' OR title LIKE '%joc%' THEN 'gaming'
    WHEN title LIKE '%sport%' OR title LIKE '%fotbal%' THEN 'sport'
    WHEN title LIKE '%voluntariat%' OR title LIKE '%ajutor%' THEN 'voluntariat'
    WHEN title LIKE '%muzica%' OR title LIKE '%concert%' THEN 'muzica'  
    WHEN title LIKE '%hackathon%' OR title LIKE '%cod%' THEN 'hackathon'
    WHEN title LIKE '%citit%' OR title LIKE '%carte%' THEN 'citit'
    WHEN title LIKE '%study%' OR title LIKE '%invatat%' THEN 'study'
    ELSE 'general'
END
WHERE tags IS NULL OR tags = '';

-- 4. Add more housing requests with preferences for better AI algorithm demo
INSERT INTO housing_requests (student_id, dorm_pref1, dorm_pref2, dorm_pref3, room_size_pref, medical_note, 
                             status, preferences_snapshot, created_at, updated_at,
                             medical_priority, continuity, backlogs)
SELECT 
    u.id as student_id,
    'C13' as dorm_pref1,
    'C14' as dorm_pref2, 
    'C9' as dorm_pref3,
    CASE WHEN RAND() > 0.7 THEN 'SINGLE' ELSE 'DOUBLE' END as room_size_pref,
    CASE WHEN RAND() > 0.9 THEN 'Alergie praf' ELSE NULL END as medical_note,
    'SUBMITTED' as status,
    JSON_OBJECT(
        'cleanliness', pp.cleanliness,
        'quiet_hours', pp.quiet_hours,
        'smoker', pp.smoker,
        'ac_usage', pp.ac_usage,
        'sociability', pp.sociability,
        'bedtime', pp.bedtime
    ) as preferences_snapshot,
    DATE_SUB(NOW(), INTERVAL FLOOR(RAND() * 60) DAY) as created_at,
    NOW() as updated_at,
    CASE WHEN RAND() > 0.95 THEN 1 ELSE 0 END as medical_priority,
    CASE WHEN RAND() > 0.8 THEN 1 ELSE 0 END as continuity,
    FLOOR(RAND() * 3) as backlogs
FROM users u
JOIN preference_profiles pp ON u.id = pp.student_id
WHERE u.role = 'STUDENT'
  AND NOT EXISTS (SELECT 1 FROM housing_requests hr WHERE hr.student_id = u.id)
  AND RAND() > 0.4  -- 60% of students have requests
ON DUPLICATE KEY UPDATE 
    preferences_snapshot = VALUES(preferences_snapshot),
    updated_at = NOW();

-- 5. Verification queries
SELECT 
    'Students total' as metric,
    COUNT(*) as count
FROM users WHERE role = 'STUDENT'

UNION ALL

SELECT 
    'Students with preferences' as metric,
    COUNT(*) as count  
FROM users u 
JOIN preference_profiles pp ON u.id = pp.student_id 
WHERE u.role = 'STUDENT'

UNION ALL

SELECT 
    'Events with tags' as metric,
    COUNT(*) as count
FROM events 
WHERE tags IS NOT NULL AND tags != ''

UNION ALL

SELECT 
    'Housing requests SUBMITTED' as metric,
    COUNT(*) as count
FROM housing_requests 
WHERE status = 'SUBMITTED'

UNION ALL

SELECT 
    'Event signups total' as metric,
    COUNT(*) as count
FROM event_signups;
