-- V3_1__normalize_collations.sql

-- Asumăm că dorms (V2) și rooms există deja.
-- Normalizăm charset/collation ca să dispară "Illegal mix of collations".
ALTER TABLE dorms CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
ALTER TABLE rooms CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
