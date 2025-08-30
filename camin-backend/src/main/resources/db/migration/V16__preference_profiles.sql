-- V16__preference_profiles.sql
-- Creează tabela preference_profiles pentru preferințele studenților

CREATE TABLE preference_profiles (
    student_id BIGINT PRIMARY KEY,
    cleanliness TINYINT NOT NULL DEFAULT 5,
    quiet_hours TINYINT NOT NULL DEFAULT 5,
    smoker BOOLEAN NOT NULL DEFAULT FALSE,
    ac_usage TINYINT NOT NULL DEFAULT 5,
    sociability TINYINT NOT NULL DEFAULT 5,
    bedtime TINYINT NOT NULL DEFAULT 5,
    w_cleanliness TINYINT NOT NULL DEFAULT 5,
    w_quiet_hours TINYINT NOT NULL DEFAULT 5,
    w_smoker TINYINT NOT NULL DEFAULT 5,
    w_ac_usage TINYINT NOT NULL DEFAULT 5,
    w_sociability TINYINT NOT NULL DEFAULT 5,
    w_bedtime TINYINT NOT NULL DEFAULT 5,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Adaugă index pentru student_id
CREATE INDEX idx_preference_profiles_student ON preference_profiles(student_id);
