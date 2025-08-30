-- V26: Add priority fields to housing_requests for AI selection and ordering
ALTER TABLE housing_requests
  ADD backlogs INT NOT NULL DEFAULT 0,
  ADD continuity BOOLEAN NOT NULL DEFAULT FALSE,
  ADD medical_priority BOOLEAN NOT NULL DEFAULT FALSE;

-- Index for AI selection and ordering
CREATE INDEX idx_hr_priority 
  ON housing_requests(status, dorm_pref1, medical_priority, continuity, backlogs, created_at);
