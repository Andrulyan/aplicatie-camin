-- Initialize dorm aggregates from rooms data
UPDATE dorms d
SET
    total_rooms = (
        SELECT COUNT(*)
        FROM rooms r
        WHERE r.dorm_id = d.id AND r.active = 1
    ),
    total_beds = (
        SELECT COALESCE(SUM(r.capacity), 0)
        FROM rooms r
        WHERE r.dorm_id = d.id AND r.active = 1
    ),
    beds_occupied = (
        SELECT COALESCE(SUM(r.beds_occupied), 0)
        FROM rooms r
        WHERE r.dorm_id = d.id AND r.active = 1
    ),
    updated_at = NOW(6)
WHERE d.id IS NOT NULL;

