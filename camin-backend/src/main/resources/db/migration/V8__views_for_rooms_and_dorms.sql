-- Create view for rooms with dorm information
CREATE OR REPLACE VIEW v_rooms AS
SELECT 
    r.id as room_id,
    r.number as room_number,
    r.floor,
    r.type as room_type,
    r.capacity,
    r.beds_occupied,
    r.active as room_active,
    r.has_bathroom,
    r.has_kitchen,
    r.monthly_rent,
    r.gender_policy,
    r.created_at as room_created_at,
    r.updated_at as room_updated_at,
    d.id as dorm_id,
    d.dorm_code as dorm_code,
    d.name as dorm_name,
    d.address as dorm_address,
    d.has_shared_kitchen,
    d.active as dorm_active,
    d.total_rooms,
    d.total_beds,
    d.beds_occupied as dorm_beds_occupied,
    d.created_at as dorm_created_at,
    d.updated_at as dorm_updated_at
FROM rooms r
JOIN dorms d ON r.dorm_id = d.id
WHERE r.active = true;

-- Create view for dorm aggregates
CREATE OR REPLACE VIEW v_dorms_agg AS
SELECT 
    d.id,
    d.dorm_code as dorm_code,
    d.name,
    d.address,
    d.has_shared_kitchen,
    d.active,
    d.total_rooms,
    d.total_beds,
    d.beds_occupied,
    (d.total_beds - d.beds_occupied) as available_beds,
    ROUND((d.beds_occupied * 100.0 / NULLIF(d.total_beds, 0)), 2) as occupancy_percentage,
    d.created_at,
    d.updated_at
FROM dorms d
WHERE d.active = true;
