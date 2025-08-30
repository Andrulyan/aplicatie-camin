-- V20__room_assignments.sql
-- Creează tabela room_assignments pentru alocările studenților în camere

CREATE TABLE room_assignments (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    from_date DATE NOT NULL,
    to_date DATE NULL,
    version INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE
);

-- Adaugă indexuri pentru performanță
CREATE INDEX idx_room_assignments_room ON room_assignments(room_id);
CREATE INDEX idx_room_assignments_student ON room_assignments(student_id);
CREATE INDEX idx_room_assignments_dates ON room_assignments(from_date, to_date);
CREATE INDEX idx_room_assignments_version ON room_assignments(version);
