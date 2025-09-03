-- V35__seed_contracts_payments_data.sql
-- Seed data pentru contracte și plăți pentru testare

-- Step 1: Creează contracte pentru primii 20 de studenți cu camere atribuite
INSERT INTO contracts (student_id, room_id, start_date, end_date, base_price, reduction, total_due, status)
SELECT 
    u.id as student_id,
    ra.room_id,
    '2024-10-01' as start_date,
    '2025-06-30' as end_date,
    r.monthly_rent as base_price,
    CASE 
        WHEN u.exemption_pct > 0 THEN r.monthly_rent * (u.exemption_pct / 100.0)
        ELSE 0.00 
    END as reduction,
    r.monthly_rent * (1.0 - COALESCE(u.exemption_pct, 0) / 100.0) * 9 as total_due,  -- 9 luni
    'ACTIVE' as status
FROM users u
JOIN room_assignments ra ON u.id = ra.student_id 
JOIN rooms r ON ra.room_id = r.id
WHERE u.role = 'STUDENT' 
AND ra.to_date IS NULL  -- Doar assignments active
LIMIT 20;

-- Step 2: Creează plăți pentru contractele create (9 luni: octombrie-iunie)
INSERT INTO payments (contract_id, month, amount, due_date, status, paid_at, method)
SELECT 
    c.id as contract_id,
    month_num,
    c.total_due / 9 as amount,  -- Împarte la 9 luni
    CASE 
        WHEN month_num >= 10 THEN DATE(CONCAT('2024-', month_num, '-15'))
        ELSE DATE(CONCAT('2025-0', month_num, '-15'))
    END as due_date,
    CASE 
        -- Primele 2 luni PAID
        WHEN month_num IN (10, 11) THEN 'PAID'
        -- Luna 12 (decembrie) OVERDUE
        WHEN month_num = 12 THEN 'OVERDUE'
        -- Restul PENDING
        ELSE 'PENDING'
    END as status,
    CASE 
        -- Doar lunile PAID au paid_at
        WHEN month_num IN (10, 11) THEN DATE_ADD(
            CASE 
                WHEN month_num >= 10 THEN DATE(CONCAT('2024-', month_num, '-15'))
                ELSE DATE(CONCAT('2025-0', month_num, '-15'))
            END, 
            INTERVAL FLOOR(RAND() * 10) DAY
        )
        ELSE NULL
    END as paid_at,
    CASE 
        -- Doar lunile PAID au method
        WHEN month_num IN (10, 11) THEN 
            CASE FLOOR(RAND() * 3)
                WHEN 0 THEN 'BANK_TRANSFER'
                WHEN 1 THEN 'CARD'
                ELSE 'CASH'
            END
        ELSE NULL
    END as method
FROM contracts c
CROSS JOIN (
    SELECT 10 as month_num UNION SELECT 11 UNION SELECT 12 UNION 
    SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION 
    SELECT 4 UNION SELECT 5 UNION SELECT 6
) months
WHERE c.status = 'ACTIVE';

-- Step 3: Actualizează unele plăți ca OVERDUE dacă au trecut de due_date
UPDATE payments 
SET status = 'OVERDUE' 
WHERE status = 'PENDING' 
AND due_date < CURDATE()
AND due_date >= '2024-10-15';  -- Doar pentru luna octombrie și noiembrie

-- Step 4: Adaugă și câteva contracte CLOSED pentru istoric
INSERT INTO contracts (student_id, room_id, start_date, end_date, base_price, reduction, total_due, status)
SELECT 
    u.id as student_id,
    r.id as room_id,
    '2023-10-01' as start_date,
    '2024-06-30' as end_date,
    r.monthly_rent as base_price,
    0.00 as reduction,
    r.monthly_rent * 9 as total_due,
    'CLOSED' as status
FROM users u
CROSS JOIN (SELECT id, monthly_rent FROM rooms ORDER BY RAND() LIMIT 1) r
WHERE u.role = 'STUDENT' 
AND u.id BETWEEN 21 AND 25  -- Doar 5 contracte istorice
AND NOT EXISTS (
    SELECT 1 FROM room_assignments ra 
    WHERE ra.student_id = u.id AND ra.to_date IS NULL
)
LIMIT 5;

-- Step 5: Log pentru verificare
-- SELECT 'Contracte create: ' as info, COUNT(*) as count FROM contracts WHERE status = 'ACTIVE';
-- SELECT 'Plati create: ' as info, COUNT(*) as count FROM payments;
-- SELECT 'Plati PAID: ' as info, COUNT(*) as count FROM payments WHERE status = 'PAID';
-- SELECT 'Plati PENDING: ' as info, COUNT(*) as count FROM payments WHERE status = 'PENDING';
-- SELECT 'Plati OVERDUE: ' as info, COUNT(*) as count FROM payments WHERE status = 'OVERDUE';
