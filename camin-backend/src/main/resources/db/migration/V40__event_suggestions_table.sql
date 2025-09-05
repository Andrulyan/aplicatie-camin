-- V40__event_suggestions_table.sql
-- Add event suggestions table for student event proposals

CREATE TABLE event_suggestions (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    suggested_start_at DATETIME(6) NOT NULL,
    suggested_end_at DATETIME(6) NOT NULL,
    location VARCHAR(255),
    capacity INT DEFAULT NULL,
    tags TEXT, -- CSV format: "sport,gaming,voluntariat"
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING', -- PENDING, APPROVED, REJECTED
    admin_notes TEXT,
    suggested_by BIGINT NOT NULL,
    reviewed_by BIGINT DEFAULT NULL,
    reviewed_at DATETIME(6) DEFAULT NULL,
    created_event_id BIGINT DEFAULT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    
    FOREIGN KEY (suggested_by) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (reviewed_by) REFERENCES users(id) ON DELETE SET NULL,
    FOREIGN KEY (created_event_id) REFERENCES events(id) ON DELETE SET NULL,
    
    INDEX idx_event_suggestions_status (status),
    INDEX idx_event_suggestions_suggested_by (suggested_by),
    INDEX idx_event_suggestions_reviewed_by (reviewed_by),
    INDEX idx_event_suggestions_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
