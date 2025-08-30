CREATE TABLE IF NOT EXISTS room_blueprints (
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

-- Genereaza rooms
WITH RECURSIVE bp AS (
    SELECT b.dorm_code, d.id AS dorm_id, b.floor, b.rooms, b.capacity, b.start_number
    FROM room_blueprints b
             JOIN dorms d ON d.code=b.dorm_code
),
               seq AS (
                   SELECT dorm_id, dorm_code, floor, rooms, capacity, start_number, 0 AS i
                   FROM bp
                   UNION ALL
                   SELECT dorm_id, dorm_code, floor, rooms, capacity, start_number, i+1
                   FROM seq WHERE i+1 < rooms
               )
INSERT INTO rooms (dorm_id, number, floor, capacity, active)
SELECT dorm_id,
       LPAD(start_number + i, 3, '0') AS number,
       floor, capacity, true
FROM seq;

DROP TABLE room_blueprints;
