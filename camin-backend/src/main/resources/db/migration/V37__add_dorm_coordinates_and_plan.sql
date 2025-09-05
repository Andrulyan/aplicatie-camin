-- V37__add_dorm_coordinates_and_plan.sql
-- Add latitude, longitude, rooms_count, and plan_link fields to dorms table

-- Add new columns to dorms table
ALTER TABLE dorms 
ADD COLUMN latitude DOUBLE NULL COMMENT 'Latitude coordinate for dorm location',
ADD COLUMN longitude DOUBLE NULL COMMENT 'Longitude coordinate for dorm location',
ADD COLUMN rooms_count INT NULL COMMENT 'Override for calculated room count, if manual adjustment needed',
ADD COLUMN plan_link VARCHAR(500) NULL COMMENT 'URL to floor plan/blueprint document';

-- Update default address for existing dorms that have NULL address
UPDATE dorms 
SET address = 'Splaiul Independentei 290, Regie, Sector 6, Bucuresti' 
WHERE address IS NULL OR address = '';

-- Add some sample coordinates for known dorms (approximate Regie location)
-- These are approximate coordinates for the Regie campus area
UPDATE dorms SET 
    latitude = 44.4372,
    longitude = 26.0486,
    plan_link = 'https://drive.google.com/drive/folders/1qAl9k6rsRygE0t6Hg0kctOQZX3LzvLIX'
WHERE dorm_code IN ('P3', 'P5', 'P6', 'P16', 'P22');

-- Add check constraints to ensure reasonable coordinate values
-- Latitude should be between -90 and 90
-- Longitude should be between -180 and 180
ALTER TABLE dorms 
ADD CONSTRAINT chk_dorms_latitude CHECK (latitude IS NULL OR (latitude >= -90 AND latitude <= 90)),
ADD CONSTRAINT chk_dorms_longitude CHECK (longitude IS NULL OR (longitude >= -180 AND longitude <= 180));

-- Add index on coordinates for potential geographic queries
CREATE INDEX idx_dorms_coordinates ON dorms(latitude, longitude);
