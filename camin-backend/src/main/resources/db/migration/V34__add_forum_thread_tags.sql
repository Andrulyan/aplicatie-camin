-- V34__add_forum_thread_tags.sql
-- Add tags column to forum_threads for AI recommendations

ALTER TABLE forum_threads ADD COLUMN tags TEXT;

-- Update existing threads with some sample tags based on title keywords
UPDATE forum_threads 
SET tags = CASE 
    WHEN title LIKE '%gaming%' OR title LIKE '%joc%' OR title LIKE '%game%' THEN 'gaming'
    WHEN title LIKE '%sport%' OR title LIKE '%fitness%' OR title LIKE '%fotbal%' THEN 'sport'
    WHEN title LIKE '%voluntariat%' OR title LIKE '%volunteer%' THEN 'voluntariat'
    WHEN title LIKE '%muzica%' OR title LIKE '%music%' OR title LIKE '%concert%' THEN 'muzica'
    WHEN title LIKE '%hackathon%' OR title LIKE '%coding%' OR title LIKE '%tech%' THEN 'hackathon'
    WHEN title LIKE '%citit%' OR title LIKE '%reading%' OR title LIKE '%book%' THEN 'citit'
    WHEN title LIKE '%studiu%' OR title LIKE '%study%' OR title LIKE '%exam%' THEN 'study'
    ELSE 'general'
END;
