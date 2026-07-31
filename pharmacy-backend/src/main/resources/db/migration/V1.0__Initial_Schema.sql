-- V1.0__Initial_Schema.sql

-- Create USERS table
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    firstname VARCHAR(100) NOT NULL,
    lastname VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    last_login TIMESTAMP,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);

-- Create DRUG_CATEGORIES table
CREATE TABLE drug_categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    description TEXT,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

-- Create SUPPLIERS table
CREATE TABLE suppliers (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    contact_email VARCHAR(255) NOT NULL,
    phone VARCHAR(20),
    api_endpoint VARCHAR(500),
    api_key VARCHAR(500),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

-- Create DRUGS table
CREATE TABLE drugs (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    description TEXT,
    price NUMERIC(10, 2) NOT NULL,
    category_id BIGINT NOT NULL,
    supplier_id BIGINT NOT NULL,
    expiry_date DATE NOT NULL,
    dosage VARCHAR(100),
    manufacturer VARCHAR(255),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    FOREIGN KEY (category_id) REFERENCES drug_categories(id),
    FOREIGN KEY (supplier_id) REFERENCES suppliers(id)
);

CREATE INDEX idx_drug_name ON drugs(name);
CREATE INDEX idx_drug_category ON drugs(category_id);
CREATE INDEX idx_drug_expiry ON drugs(expiry_date);

-- Create PHARMACIES table
CREATE TABLE pharmacies (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    address VARCHAR(500) NOT NULL,
    city VARCHAR(100) NOT NULL,
    phone VARCHAR(20),
    email VARCHAR(255),
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE INDEX idx_pharmacy_city ON pharmacies(city);

-- Create PHARMACY_INVENTORY table
CREATE TABLE pharmacy_inventory (
    id BIGSERIAL PRIMARY KEY,
    pharmacy_id BIGINT NOT NULL,
    drug_id BIGINT NOT NULL,
    quantity INTEGER NOT NULL,
    min_threshold INTEGER NOT NULL DEFAULT 10,
    max_threshold INTEGER NOT NULL DEFAULT 1000,
    last_updated TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL,
    FOREIGN KEY (pharmacy_id) REFERENCES pharmacies(id),
    FOREIGN KEY (drug_id) REFERENCES drugs(id),
    UNIQUE(pharmacy_id, drug_id)
);

CREATE INDEX idx_inventory_pharmacy ON pharmacy_inventory(pharmacy_id);
CREATE INDEX idx_inventory_drug ON pharmacy_inventory(drug_id);
CREATE INDEX idx_inventory_quantity ON pharmacy_inventory(quantity);

-- Create ORDERS table
CREATE TABLE orders (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    order_date TIMESTAMP NOT NULL,
    status VARCHAR(50) NOT NULL,
    total_price NUMERIC(12, 2) NOT NULL,
    notes TEXT,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE INDEX idx_order_user ON orders(user_id);
CREATE INDEX idx_order_status ON orders(status);
CREATE INDEX idx_order_date ON orders(order_date);

-- Create ORDER_ITEMS table
CREATE TABLE order_items (
    id BIGSERIAL PRIMARY KEY,
    order_id BIGINT NOT NULL,
    drug_id BIGINT NOT NULL,
    quantity INTEGER NOT NULL,
    unit_price NUMERIC(10, 2) NOT NULL,
    total_price NUMERIC(12, 2) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    FOREIGN KEY (order_id) REFERENCES orders(id),
    FOREIGN KEY (drug_id) REFERENCES drugs(id)
);

CREATE INDEX idx_order_item_order ON order_items(order_id);
CREATE INDEX idx_order_item_drug ON order_items(drug_id);

-- Create AUDIT_LOGS table
CREATE TABLE audit_logs (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    entity_id BIGINT NOT NULL,
    details TEXT,
    ip_address VARCHAR(45),
    timestamp TIMESTAMP NOT NULL
);

CREATE INDEX idx_audit_user ON audit_logs(user_id);
CREATE INDEX idx_audit_timestamp ON audit_logs(timestamp);
CREATE INDEX idx_audit_entity ON audit_logs(entity_type);

-- Insert default data
INSERT INTO users (email, firstname, lastname, password_hash, role, created_at, updated_at, active)
VALUES ('admin@pharmacy.com', 'Admin', 'User', '$2a$10$slYQmyNdGzin7olVVCb1Be7DlH.PKZbv5H8KnzzVgXXbVxzy6QFDM', 'ADMIN', NOW(), NOW(), TRUE);

INSERT INTO drug_categories (name, description, created_at, updated_at)
VALUES 
('Antibiotics', 'Antibiotic medications', NOW(), NOW()),
('Pain Relief', 'Pain relief medications', NOW(), NOW()),
('Vitamins', 'Vitamin supplements', NOW(), NOW());

INSERT INTO suppliers (name, contact_email, phone, created_at, updated_at, active)
VALUES 
('Global Pharma', 'contact@globalpharma.com', '+1234567890', NOW(), NOW(), TRUE),
('MediSupply', 'info@medisupply.com', '+0987654321', NOW(), NOW(), TRUE);

INSERT INTO pharmacies (name, address, city, phone, email, created_at, updated_at, active)
VALUES 
('Central Pharmacy', '123 Main St', 'New York', '+1111111111', 'central@pharmacy.com', NOW(), NOW(), TRUE),
('Downtown Pharmacy', '456 Oak Ave', 'Boston', '+2222222222', 'downtown@pharmacy.com', NOW(), NOW(), TRUE),
('Community Health', '789 Oak Rd', 'Chicago', '+3333333333', 'community@pharmacy.com', NOW(), NOW(), TRUE);

-- Insert more drugs
INSERT INTO drugs (name, description, price, category_id, supplier_id, expiry_date, created_at, updated_at, active)
VALUES 
('Amoxicillin 500mg', 'Penicillin antibiotic', 5.50, 1, 1, '2026-12-31', NOW(), NOW(), TRUE),
('Ibuprofen 400mg', 'Pain reliever', 2.30, 2, 2, '2026-06-30', NOW(), NOW(), TRUE),
('Aspirin 100mg', 'Pain relief', 1.50, 2, 1, '2026-09-15', NOW(), NOW(), TRUE),
('Vitamin C 1000mg', 'Immune supplement', 4.00, 3, 1, '2027-03-20', NOW(), NOW(), TRUE),
('Vitamin B Complex', 'B vitamins', 3.25, 3, 2, '2027-06-15', NOW(), NOW(), TRUE),
('Lisinopril 10mg', 'Blood pressure', 8.75, 1, 2, '2026-11-30', NOW(), NOW(), TRUE);

-- Insert inventory
INSERT INTO pharmacy_inventory (pharmacy_id, drug_id, quantity, min_threshold, max_threshold, last_updated, created_at)
VALUES 
(1, 1, 450, 100, 500, NOW(), NOW()),
(1, 2, 950, 200, 1000, NOW(), NOW()),
(1, 3, 750, 100, 800, NOW(), NOW()),
(1, 4, 180, 100, 250, NOW(), NOW()),
(1, 5, 420, 150, 450, NOW(), NOW()),
(1, 6, 280, 100, 300, NOW(), NOW()),
(2, 1, 350, 100, 500, NOW(), NOW()),
(2, 2, 750, 200, 1000, NOW(), NOW()),
(3, 3, 320, 100, 350, NOW(), NOW()),
(3, 4, 150, 75, 200, NOW(), NOW()),
(3, 5, 200, 100, 250, NOW(), NOW()),
(3, 6, 280, 100, 300, NOW(), NOW());
