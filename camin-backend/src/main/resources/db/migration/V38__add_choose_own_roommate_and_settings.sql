-- V38__add_choose_own_roommate_and_settings.sql
-- Add chooseOwnRoommate field to housing_requests and create settings table

-- Add chooseOwnRoommate field to housing_requests
ALTER TABLE housing_requests 
ADD COLUMN choose_own_roommate BOOLEAN NOT NULL DEFAULT FALSE
COMMENT 'Whether student wants to choose their own roommate';

-- Create settings table for application configuration
CREATE TABLE settings (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    setting_key VARCHAR(255) NOT NULL UNIQUE,
    setting_value TEXT,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Insert default housing deadline setting (24 hours before semester start)
INSERT INTO settings (setting_key, setting_value, description) VALUES 
('housing.deadline', '2025-09-15T23:59:59', 'Deadline for housing request editing (ISO datetime)');

-- Add index for quick lookups
CREATE INDEX idx_settings_key ON settings(setting_key);

