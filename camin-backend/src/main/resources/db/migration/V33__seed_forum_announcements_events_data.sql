-- V33__seed_forum_announcements_events_data.sql
-- Seed data for forum categories, threads, posts, announcements and events

-- Insert forum categories
INSERT INTO forum_categories (name, description, is_locked, created_at) VALUES
('General', 'Discutii generale despre viata in camine', false, NOW()),
('Events', 'Anunturi si discutii despre evenimente', false, NOW()),
('Support', 'Suport tehnic si intrebari administrative', false, NOW())
ON DUPLICATE KEY UPDATE 
name = VALUES(name),
description = VALUES(description);

-- Insert forum threads (using existing users)
INSERT INTO forum_threads (category_id, author_id, title, created_at, updated_at, is_locked, is_pinned) 
SELECT 
    c.id as category_id,
    u.id as author_id,
    CASE 
        WHEN c.name = 'General' AND ROW_NUMBER() OVER (PARTITION BY c.id ORDER BY u.id) = 1 THEN 'Reguli generale ale forumului'
        WHEN c.name = 'General' AND ROW_NUMBER() OVER (PARTITION BY c.id ORDER BY u.id) = 2 THEN 'Prezentari - student nou'
        WHEN c.name = 'Events' AND ROW_NUMBER() OVER (PARTITION BY c.id ORDER BY u.id) = 1 THEN 'Turneu FIFA in P22'
        WHEN c.name = 'Events' AND ROW_NUMBER() OVER (PARTITION BY c.id ORDER BY u.id) = 2 THEN 'Seara de board games'
        WHEN c.name = 'Support' AND ROW_NUMBER() OVER (PARTITION BY c.id ORDER BY u.id) = 1 THEN 'Probleme cu internetul'
        WHEN c.name = 'Support' AND ROW_NUMBER() OVER (PARTITION BY c.id ORDER BY u.id) = 2 THEN 'Cum resetez parola?'
    END as title,
    NOW() - INTERVAL FLOOR(RAND() * 7) DAY as created_at,
    NOW() - INTERVAL FLOOR(RAND() * 7) DAY as updated_at,
    false as is_locked,
    CASE 
        WHEN c.name = 'General' AND ROW_NUMBER() OVER (PARTITION BY c.id ORDER BY u.id) = 1 THEN true
        ELSE false
    END as is_pinned
FROM forum_categories c
CROSS JOIN (SELECT id FROM users WHERE role = 'STUDENT' LIMIT 2) u
WHERE c.id IS NOT NULL
ORDER BY c.id, u.id
LIMIT 6;

-- Insert forum posts for the threads
INSERT INTO forum_posts (thread_id, author_id, content, created_at)
SELECT 
    t.id as thread_id,
    u.id as author_id,
    CASE 
        WHEN t.title LIKE '%Reguli%' THEN 'Bun venit pe forumul studentilor! Va rugam sa respectati regulile de baza: fiti respectuosi, evitati spam-ul si ajutati-va reciproc.'
        WHEN t.title LIKE '%Prezentari%' THEN 'Salut! Sunt student nou in P22, camera 203. Ma bucur sa fac parte din comunitate!'
        WHEN t.title LIKE '%FIFA%' THEN 'Organizez un turneu de FIFA in sala de recreere din P22. Cine se inscrie?'
        WHEN t.title LIKE '%board games%' THEN 'Cineva interesat de o seara de Monopoly si UNO? Sambata seara in clubul P16.'
        WHEN t.title LIKE '%internet%' THEN 'Internetul din camera mea merge foarte greu. A mai avut cineva problema asta?'
        WHEN t.title LIKE '%parola%' THEN 'Am uitat parola de la contul meu. Cum pot sa o resetez?'
        ELSE CONCAT('Comentariu pentru thread: ', t.title)
    END as content,
    t.created_at + INTERVAL FLOOR(RAND() * 24) HOUR as created_at
FROM forum_threads t
CROSS JOIN (SELECT id FROM users WHERE role = 'STUDENT' ORDER BY RAND() LIMIT 1) u
WHERE t.id IS NOT NULL;

-- Add more posts to make it 20 total
INSERT INTO forum_posts (thread_id, author_id, content, created_at)
SELECT 
    t.id as thread_id,
    u.id as author_id,
    CASE 
        WHEN t.title LIKE '%Reguli%' THEN 'Multumesc pentru clarificari! Sunt nou aici si imi place deja atmosfera.'
        WHEN t.title LIKE '%Prezentari%' THEN 'Salut! Si eu sunt nou, in P16. Poate ne intalnim la cantina!'
        WHEN t.title LIKE '%FIFA%' THEN 'Ma inscriu! Cand si unde ne intalnim?'
        WHEN t.title LIKE '%board games%' THEN 'Super idee! Vin si eu cu Catan daca vrei.'
        WHEN t.title LIKE '%internet%' THEN 'Si la mine la fel. Am sunat la support si mi-au zis ca lucreaza la problema.'
        WHEN t.title LIKE '%parola%' THEN 'Merge prin aplicatie, butonul "Forgot Password".'
        ELSE CONCAT('Alt comentariu pentru: ', t.title)
    END as content,
    t.created_at + INTERVAL (FLOOR(RAND() * 48) + 24) HOUR as created_at
FROM forum_threads t
CROSS JOIN (SELECT id FROM users WHERE role = 'STUDENT' ORDER BY RAND() LIMIT 1) u
WHERE t.id IS NOT NULL
LIMIT 14;

-- Insert announcements
INSERT INTO announcements (title, body, published_at, expires_at, audience, created_at) VALUES
('Programul de iarna al cantinei', 
 'Incepand cu 15 decembrie, cantina va avea program redus: 7:00-9:00, 12:00-14:00, 18:00-20:00. Programul normal se reia pe 8 ianuarie.',
 NOW() - INTERVAL 2 DAY, 
 NOW() + INTERVAL 30 DAY, 
 'ALL', 
 NOW() - INTERVAL 2 DAY),

('Intreruperi programate ale apei calde', 
 'Pe data de 20 decembrie intre orele 9:00-17:00 va fi intrerupta apa calda in caminele P22 si P16 pentru lucrari de mentenanta.',
 NOW() - INTERVAL 1 DAY, 
 NOW() + INTERVAL 5 DAY, 
 'DORM', 
 NOW() - INTERVAL 1 DAY),

('Concurs fotografii de iarna', 
 'Participa la concursul nostru de fotografii! Tema: "Iarna in campus". Premii pentru primii 3 clasati. Trimite fotografiile pe email pana pe 31 decembrie.',
 NOW(), 
 NOW() + INTERVAL 20 DAY, 
 'ALL', 
 NOW());

-- Insert events with various tags
INSERT INTO events (title, description, start_at, end_at, location, capacity, tags, created_by, created_at) VALUES
('Turneu de table tennis', 
 'Turneu de tenis de masa pentru toti studentii din camine. Inscrierea se face pe loc.',
 NOW() + INTERVAL 3 DAY + INTERVAL 19 HOUR, 
 NOW() + INTERVAL 3 DAY + INTERVAL 22 HOUR, 
 'Sala de sport P22', 
 16, 
 'sport,competition,table-tennis',
 (SELECT id FROM users WHERE role = 'ADMIN' LIMIT 1),
 NOW()),

('Gaming Night - CS2 Tournament', 
 'Turneu de Counter-Strike 2. Echipe de 5 jucatori. Premii pentru castigatori!',
 NOW() + INTERVAL 5 DAY + INTERVAL 20 HOUR, 
 NOW() + INTERVAL 5 DAY + INTERVAL 23 HOUR, 
 'Sala de calculatoare P16', 
 20, 
 'gaming,esports,cs2,competition',
 (SELECT id FROM users WHERE role = 'ADMIN' LIMIT 1),
 NOW()),

('Workshop voluntariat - Craciun pentru copii', 
 'Organizam cadouri pentru copiii dintr-un orfelinat. Ajuta-ne sa le facem Craciunul mai frumos!',
 NOW() + INTERVAL 7 DAY + INTERVAL 16 HOUR, 
 NOW() + INTERVAL 7 DAY + INTERVAL 20 HOUR, 
 'Club P5', 
 30, 
 'voluntariat,christmas,charity,community',
 (SELECT id FROM users WHERE role = 'STUDENT' LIMIT 1),
 NOW()),

('Seara de muzica live', 
 'Studenti muzicieni vor canta live. Atmosfera relaxanta, intrare libera.',
 NOW() + INTERVAL 10 DAY + INTERVAL 19 HOUR, 
 NOW() + INTERVAL 10 DAY + INTERVAL 22 HOUR, 
 'Terasa P3', 
 50, 
 'music,live,acoustic,entertainment',
 (SELECT id FROM users WHERE role = 'STUDENT' LIMIT 1),
 NOW()),

('Hackathon: Smart Campus', 
 'Competitie de programare pe tema "Smart Campus". 48 de ore pentru a dezvolta solutii inovative.',
 NOW() + INTERVAL 14 DAY + INTERVAL 18 HOUR, 
 NOW() + INTERVAL 16 DAY + INTERVAL 18 HOUR, 
 'Laborator P22', 
 24, 
 'hackathon,programming,tech,innovation,ai',
 (SELECT id FROM users WHERE role = 'ADMIN' LIMIT 1),
 NOW());

-- Insert some event signups
INSERT INTO event_signups (event_id, student_id, status, created_at)
SELECT 
    e.id as event_id,
    u.id as student_id,
    CASE 
        WHEN RAND() < 0.6 THEN 'GOING'
        WHEN RAND() < 0.8 THEN 'INTERESTED' 
        ELSE 'CANCELLED'
    END as status,
    e.created_at + INTERVAL FLOOR(RAND() * 24) HOUR as created_at
FROM events e
CROSS JOIN (SELECT id FROM users WHERE role = 'STUDENT' ORDER BY RAND() LIMIT 3) u
WHERE e.capacity IS NOT NULL
ORDER BY RAND()
LIMIT 10;
