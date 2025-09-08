-- V43: Create messages table for chat functionality between roommates
-- Author: System
-- Date: 2025-09-08

CREATE TABLE messages (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    -- Message participants
    sender_id BIGINT NOT NULL,
    receiver_id BIGINT NOT NULL,
    room_id BIGINT NOT NULL,
    
    -- Message content
    content TEXT NOT NULL,
    message_type ENUM('TEXT', 'NOTIFICATION', 'ANNOUNCEMENT') NOT NULL DEFAULT 'TEXT',
    
    -- Message status
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    is_edited BOOLEAN NOT NULL DEFAULT FALSE,
    
    -- Timestamps
    sent_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    edited_at DATETIME NULL,
    
    -- Audit fields (from BaseEntity)
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    -- Foreign key constraints
    CONSTRAINT fk_messages_sender FOREIGN KEY (sender_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_messages_receiver FOREIGN KEY (receiver_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT fk_messages_room FOREIGN KEY (room_id) REFERENCES rooms (id) ON DELETE CASCADE,
    
    -- Indexes for performance
    INDEX idx_messages_conversation (sender_id, receiver_id, room_id, sent_at),
    INDEX idx_messages_room_chronological (room_id, sent_at),
    INDEX idx_messages_receiver_unread (receiver_id, room_id, is_read),
    INDEX idx_messages_recent (sent_at),
    
    -- Constraints
    CONSTRAINT chk_messages_content_length CHECK (CHAR_LENGTH(content) >= 1 AND CHAR_LENGTH(content) <= 1000),
    CONSTRAINT chk_messages_different_users CHECK (sender_id != receiver_id)
    
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Add some initial system messages for existing room assignments (optional)
INSERT INTO messages (sender_id, receiver_id, room_id, content, message_type, sent_at)
SELECT 
    ra1.student_id as sender_id,
    ra2.student_id as receiver_id,
    ra1.room_id,
    CONCAT('👋 Bună! Suntem colegi de cameră în camera ', r.number, '. Să stăm de vorbă!') as content,
    'NOTIFICATION' as message_type,
    NOW() as sent_at
FROM room_assignments ra1
JOIN room_assignments ra2 ON ra1.room_id = ra2.room_id AND ra1.student_id < ra2.student_id
JOIN rooms r ON ra1.room_id = r.id
WHERE ra1.to_date IS NULL 
  AND ra2.to_date IS NULL
  AND ra1.student_id != ra2.student_id
LIMIT 50; -- Limit to avoid too many initial messages

-- Grant necessary permissions (if using specific database users)
-- GRANT SELECT, INSERT, UPDATE ON messages TO 'camin_app'@'localhost';

COMMIT;
