-- 1. Creaza batch-uri pentru căminele corecte P3, P5, P6, P16, P22
INSERT INTO assignment_batches (dorm_id, gender, algorithm, status, total_requests, total_proposals, created_at, updated_at)
SELECT 
    d.id as dorm_id,
    u.gender,
    'BASELINE' as algorithm,
    'PENDING' as status,
    COUNT(*) as total_requests,
    0 as total_proposals,
    NOW() - INTERVAL FLOOR(RAND() * 7) DAY as created_at,
    NOW() as updated_at
FROM housing_requests hr
JOIN users u ON hr.student_id = u.id
JOIN dorms d ON d.dorm_code = hr.dorm_pref1  -- Foloseste dorm_code pentru join
WHERE hr.status = 'SUBMITTED'
  AND hr.dorm_pref1 IN ('P3', 'P5', 'P6', 'P16', 'P22')  -- Căminele corecte
  AND u.gender IN ('MALE', 'FEMALE')
GROUP BY d.id, u.gender
HAVING COUNT(*) >= 5  -- Doar pentru combinatii cu cel putin 5 requests
ORDER BY COUNT(*) DESC
LIMIT 8;COUNT(*) >= 5  -- Doar pentru combinatii cu cel putin 5 requests
ORDER BY COUNT(*) DESC
LIMIT 8;

-- 2. Creaza sample proposals pentru primul batch (pentru demo)
SET @batch_id = (SELECT id FROM assignment_batches ORDER BY created_at DESC LIMIT 1);

INSERT INTO proposals (batch_id, student_id, room_id, score, priority_reasons, created_at)
SELECT 
    @batch_id,
    hr.student_id,
    r.id as room_id,
    ROUND(75 + RAND() * 20, 2) as score,  -- Random score 75-95
    JSON_OBJECT(
        'medical', hr.medical_priority,
        'continuity', hr.continuity,
        'backlogs', hr.backlogs,
        'submittedAt', hr.created_at
    ) as priority_reasons,
    NOW() as created_at
FROM housing_requests hr
JOIN users u ON hr.student_id = u.id
JOIN rooms r ON r.dorm_id = hr.dorm_pref1 AND r.gender = u.gender
WHERE hr.status = 'SUBMITTED'
  AND hr.dorm_pref1 = (SELECT dorm_id FROM assignment_batches WHERE id = @batch_id)
  AND u.gender = (SELECT gender FROM assignment_batches WHERE id = @batch_id)
  AND r.available_beds > 0
ORDER BY hr.medical_priority DESC, hr.continuity DESC, hr.backlogs ASC, hr.created_at ASC
LIMIT 15;

-- 3. Update batch cu numarul de proposals
UPDATE assignment_batches 
SET total_proposals = (
    SELECT COUNT(*) 
    FROM proposals 
    WHERE batch_id = @batch_id
),
status = 'COMPLETED'
WHERE id = @batch_id;

-- 4. Verifica rezultatele
SELECT 
    'Assignment Batches' as table_name,
    COUNT(*) as count,
    GROUP_CONCAT(CONCAT(dorm_id, '-', gender, ' (', total_requests, ' req)') SEPARATOR ', ') as details
FROM assignment_batches

UNION ALL

SELECT 
    'Proposals' as table_name,
    COUNT(*) as count,
    CONCAT('For batch: ', batch_id) as details
FROM proposals

UNION ALL

SELECT 
    'Housing Requests SUBMITTED' as table_name,
    COUNT(*) as count,
    'Ready for AI processing' as details
FROM housing_requests 
WHERE status = 'SUBMITTED';

-- 5. Quick occupancy check
SELECT 
    'Current Room Occupancy' as metric,
    CONCAT(
        COUNT(DISTINCT ra.student_id), ' / ',
        SUM(r.total_beds), ' beds (',
        ROUND((COUNT(DISTINCT ra.student_id) * 100.0) / SUM(r.total_beds), 1), '%)'
    ) as value
FROM rooms r
LEFT JOIN room_assignments ra ON r.id = ra.room_id AND ra.to_date IS NULL;
