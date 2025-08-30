INSERT INTO dorms(name, dorm_code, address, has_shared_kitchen, active, created_at, updated_at)
VALUES
    ('P22','P22','Regie', 1, 1, NOW(), NOW()),
    ('P16','P16','Regie', 1, 1, NOW(), NOW()),
    ('P6','P6','Regie',  0, 1, NOW(), NOW()),
    ('P5','P5','Regie',  0, 1, NOW(), NOW()),
    ('P3','P3','Regie',  0, 1, NOW(), NOW())
    ON DUPLICATE KEY UPDATE 
    dorm_code=VALUES(dorm_code),
    address=VALUES(address),
    has_shared_kitchen=VALUES(has_shared_kitchen),
    active=VALUES(active);
