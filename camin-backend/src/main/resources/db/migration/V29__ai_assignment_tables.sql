-- V29__ai_assignment_tables.sql
-- Create tables for AI assignment system

-- Assignment batches table
CREATE TABLE assignment_batches (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    dorm_id BIGINT NOT NULL,
    gender ENUM('M', 'F') NOT NULL,
    algorithm VARCHAR(50) NOT NULL DEFAULT 'BASELINE',
    status ENUM('PENDING', 'PROCESSING', 'COMPLETED', 'COMMITTED', 'FAILED') NOT NULL DEFAULT 'PENDING',
    total_requests INT NOT NULL DEFAULT 0,
    total_proposals INT NOT NULL DEFAULT 0,
    committed_proposals INT NOT NULL DEFAULT 0,
    processing_logs TEXT,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    processed_at DATETIME(6),
    committed_at DATETIME(6),
    
    FOREIGN KEY (dorm_id) REFERENCES dorms(id) ON DELETE RESTRICT,
    INDEX idx_assignment_batches_status (status),
    INDEX idx_assignment_batches_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Proposals table
CREATE TABLE proposals (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    batch_id BIGINT NOT NULL,
    housing_request_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    score DECIMAL(10,6) NOT NULL,
    status ENUM('PENDING', 'ACCEPTED', 'REJECTED') NOT NULL DEFAULT 'PENDING',
    priority_reasons JSON,
    compatibility_details JSON,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    decided_at DATETIME(6),
    
    FOREIGN KEY (batch_id) REFERENCES assignment_batches(id) ON DELETE CASCADE,
    FOREIGN KEY (housing_request_id) REFERENCES housing_requests(id) ON DELETE CASCADE,
    FOREIGN KEY (room_id) REFERENCES rooms(id) ON DELETE CASCADE,
    INDEX idx_proposals_batch_id (batch_id),
    INDEX idx_proposals_status (status),
    INDEX idx_proposals_score (score)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Decisions table
CREATE TABLE decisions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    proposal_id BIGINT NOT NULL UNIQUE,
    decision ENUM('ACCEPTED', 'REJECTED') NOT NULL,
    reason VARCHAR(500),
    decided_by VARCHAR(100),
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    
    FOREIGN KEY (proposal_id) REFERENCES proposals(id) ON DELETE CASCADE,
    INDEX idx_decisions_proposal_id (proposal_id),
    INDEX idx_decisions_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
