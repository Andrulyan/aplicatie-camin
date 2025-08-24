-- V1__init.sql
-- Schema minima pentru utilizatori

CREATE TABLE IF NOT EXISTS users (
                                     id                BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                                     email             VARCHAR(255) NOT NULL UNIQUE,
    password_hash     VARCHAR(100) NOT NULL,            -- bcrypt ~60 chars; lasam 100 pentru spatiu
    full_name         VARCHAR(255) NOT NULL,
    faculty           VARCHAR(100),
    field             VARCHAR(100),
    study_level       VARCHAR(10),                      -- ex: L/M/D
    year_of_study     INT,
    funding_type      VARCHAR(50),                      -- ex: buget/taxa (daca vrem ENUM, il punem intr-o migrare viitoare)
    role              ENUM('ADMIN','STUDENT') NOT NULL,
    must_change_password TINYINT(1) NOT NULL DEFAULT 1,
    created_at        TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    -- indexe utile
    INDEX idx_users_email (email)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
