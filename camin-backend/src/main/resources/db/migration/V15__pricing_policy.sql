-- V15__pricing_policy.sql
-- Creează tabela pricing_policy pentru prețurile de bază

CREATE TABLE pricing_policy (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    funding_type ENUM('BUDGET','TAXA') NOT NULL,
    base_price DECIMAL(10,2) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Inserează prețurile de bază
INSERT INTO pricing_policy(funding_type, base_price) VALUES 
    ('BUDGET', 150.00), 
    ('TAXA', 300.00);

-- Adaugă index pentru funding_type
CREATE INDEX idx_pricing_policy_funding_type ON pricing_policy(funding_type);
