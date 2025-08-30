INSERT INTO dorms(name, address, has_shared_kitchen, active)
VALUES
    ('P22','Regie', 1, 1),
    ('P16','Regie', 1, 1),
    ('P6','Regie',  0, 1),
    ('P5','Regie',  0, 1),
    ('P3','Regie',  0, 1)
    ON DUPLICATE KEY UPDATE address=VALUES(address),
    has_shared_kitchen=VALUES(has_shared_kitchen),
                         active=VALUES(active);
