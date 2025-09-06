-- V41__add_version_to_preference_profiles.sql
-- Add version column to preference_profiles for optimistic locking

ALTER TABLE preference_profiles 
ADD COLUMN version INT NOT NULL DEFAULT 0;

-- Create index for version field (useful for optimistic locking queries)
CREATE INDEX idx_preference_profiles_version ON preference_profiles(version);
