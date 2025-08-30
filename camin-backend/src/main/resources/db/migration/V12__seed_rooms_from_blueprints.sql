-- Drop table if exists and recreate (idempotent)
DROP TABLE IF EXISTS room_blueprints;
CREATE TABLE room_blueprints (
    dorm_code VARCHAR(10) NOT NULL,
    floor INT NOT NULL,
    rooms INT NOT NULL,
    capacity INT NOT NULL,
    start_number INT NOT NULL
);

-- P22: parter 37 (de la 11 -> "011"); etajele 1-4: cate 40 (de la 101)
INSERT INTO room_blueprints(dorm_code,floor,rooms,capacity,start_number) VALUES
                                                                             ('P22',0,37,2,11),
                                                                             ('P22',1,40,2,101),
                                                                             ('P22',2,40,2,201),
                                                                             ('P22',3,40,2,301),
                                                                             ('P22',4,40,2,401);

-- P16: parter 42 (de la 1), etaje 1-5 cate 43
INSERT INTO room_blueprints VALUES
                                ('P16',0,42,2,1),
                                ('P16',1,43,2,101),
                                ('P16',2,43,2,201),
                                ('P16',3,43,2,301),
                                ('P16',4,43,2,401),
                                ('P16',5,43,2,501);

-- P6: total 82 de camere, aproximam 0..5 (ajusteaza daca vrei exact pe parter)
INSERT INTO room_blueprints VALUES
                                ('P6',0,2,4,1),
                                ('P6',1,16,4,101),
                                ('P6',2,16,4,201),
                                ('P6',3,16,4,301),
                                ('P6',4,16,4,401),
                                ('P6',5,16,4,501);

-- P5: 106 camere (parter 16 + 5x18)
INSERT INTO room_blueprints VALUES
                                ('P5',0,16,4,1),
                                ('P5',1,18,4,101),
                                ('P5',2,18,4,201),
                                ('P5',3,18,4,301),
                                ('P5',4,18,4,401),
                                ('P5',5,18,4,501);

-- P3: 99 de camere (parter 14 + 5x17; 17 ~ 8x2 + 1 singular)
INSERT INTO room_blueprints VALUES
                                ('P3',0,14,4,1),
                                ('P3',1,17,4,101),
                                ('P3',2,17,4,201),
                                ('P3',3,17,4,301),
                                ('P3',4,17,4,401),
                                ('P3',5,17,4,501);

-- Genereaza rooms (MySQL 8.0+ compatible) - idempotent
INSERT INTO rooms (dorm_id, number, floor, capacity, active, created_at, updated_at)
SELECT 
    d.id AS dorm_id,
    LPAD(b.start_number + numbers.n, 3, '0') AS number,
    b.floor, 
    b.capacity, 
    true,
    NOW(),
    NOW()
FROM room_blueprints b
JOIN dorms d ON d.dorm_code = b.dorm_code
JOIN (
    SELECT 0 AS n UNION SELECT 1 UNION SELECT 2 UNION SELECT 3 UNION SELECT 4 UNION
    SELECT 5 UNION SELECT 6 UNION SELECT 7 UNION SELECT 8 UNION SELECT 9 UNION
    SELECT 10 UNION SELECT 11 UNION SELECT 12 UNION SELECT 13 UNION SELECT 14 UNION
    SELECT 15 UNION SELECT 16 UNION SELECT 17 UNION SELECT 18 UNION SELECT 19 UNION
    SELECT 20 UNION SELECT 21 UNION SELECT 22 UNION SELECT 23 UNION SELECT 24 UNION
    SELECT 25 UNION SELECT 26 UNION SELECT 27 UNION SELECT 28 UNION SELECT 29 UNION
    SELECT 30 UNION SELECT 31 UNION SELECT 32 UNION SELECT 33 UNION SELECT 34 UNION
    SELECT 35 UNION SELECT 36 UNION SELECT 37 UNION SELECT 38 UNION SELECT 39 UNION
    SELECT 40 UNION SELECT 41 UNION SELECT 42 UNION SELECT 43 UNION SELECT 44 UNION
    SELECT 45 UNION SELECT 46 UNION SELECT 47 UNION SELECT 48 UNION SELECT 49 UNION
    SELECT 50 UNION SELECT 51 UNION SELECT 52 UNION SELECT 53 UNION SELECT 54 UNION
    SELECT 55 UNION SELECT 56 UNION SELECT 57 UNION SELECT 58 UNION SELECT 59 UNION
    SELECT 60 UNION SELECT 61 UNION SELECT 62 UNION SELECT 63 UNION SELECT 64 UNION
    SELECT 65 UNION SELECT 66 UNION SELECT 67 UNION SELECT 68 UNION SELECT 69 UNION
    SELECT 70 UNION SELECT 71 UNION SELECT 72 UNION SELECT 73 UNION SELECT 74 UNION
    SELECT 75 UNION SELECT 76 UNION SELECT 77 UNION SELECT 78 UNION SELECT 79 UNION
    SELECT 80 UNION SELECT 81 UNION SELECT 82 UNION SELECT 83 UNION SELECT 84 UNION
    SELECT 85 UNION SELECT 86 UNION SELECT 87 UNION SELECT 88 UNION SELECT 89 UNION
    SELECT 90 UNION SELECT 91 UNION SELECT 92 UNION SELECT 93 UNION SELECT 94 UNION
    SELECT 95 UNION SELECT 96 UNION SELECT 97 UNION SELECT 98 UNION SELECT 99 UNION
    SELECT 100
) numbers ON numbers.n < b.rooms
WHERE NOT EXISTS (
    SELECT 1 FROM rooms r 
    WHERE r.dorm_id = d.id 
    AND r.number = LPAD(b.start_number + numbers.n, 3, '0')
);

DROP TABLE room_blueprints;
