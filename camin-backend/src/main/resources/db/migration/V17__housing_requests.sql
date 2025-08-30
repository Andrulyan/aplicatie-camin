-- V17__housing_requests.sql
-- Creează tabela housing_requests pentru cererile de cazare

CREATE TABLE housing_requests (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    dorm_pref1 VARCHAR(10),
    dorm_pref2 VARCHAR(10),
    dorm_pref3 VARCHAR(10),
    room_size_pref TINYINT,
    medical_note VARCHAR(255),
    status ENUM('DRAFT','SUBMITTED','PROPOSED','ASSIGNED','REJECTED') NOT NULL DEFAULT 'DRAFT',
    snapshot_preferences_json JSON,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Adaugă indexuri pentru performanță
CREATE INDEX idx_housing_requests_student ON housing_requests(student_id);
CREATE INDEX idx_housing_requests_status ON housing_requests(status);
CREATE INDEX idx_housing_requests_status_dorm_pref1 ON housing_requests(status, dorm_pref1);
