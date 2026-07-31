-- V1.1__Insert_Sample_Data.sql
-- Insert sample data if not already present

INSERT INTO drug_categories (name, description, created_at, updated_at)
VALUES 
('Antibiotics', 'Antibiotic medications', NOW(), NOW()),
('Pain Relief', 'Pain relief medications', NOW(), NOW()),
('Vitamins', 'Vitamin supplements', NOW(), NOW())
ON CONFLICT (name) DO NOTHING;

INSERT INTO suppliers (name, contact_email, phone, created_at, updated_at, active)
VALUES 
('Global Pharma', 'contact@globalpharma.com', '+1234567890', NOW(), NOW(), TRUE),
('MediSupply', 'info@medisupply.com', '+0987654321', NOW(), NOW(), TRUE)
ON CONFLICT (name) DO NOTHING;

INSERT INTO pharmacies (name, address, city, phone, email, created_at, updated_at, active)
VALUES 
('Central Pharmacy', '123 Main St', 'New York', '+1111111111', 'central@pharmacy.com', NOW(), NOW(), TRUE),
('Downtown Pharmacy', '456 Oak Ave', 'Boston', '+2222222222', 'downtown@pharmacy.com', NOW(), NOW(), TRUE),
('Community Health', '789 Oak Rd', 'Chicago', '+3333333333', 'community@pharmacy.com', NOW(), NOW(), TRUE)
ON CONFLICT (name) DO NOTHING;

INSERT INTO drugs (name, description, price, category_id, supplier_id, expiry_date, created_at, updated_at, active)
VALUES 
('Amoxicillin 500mg', 'Penicillin antibiotic', 5.50, 1, 1, '2026-12-31', NOW(), NOW(), TRUE),
('Ibuprofen 400mg', 'Pain reliever', 2.30, 2, 2, '2026-06-30', NOW(), NOW(), TRUE),
('Aspirin 100mg', 'Pain relief', 1.50, 2, 1, '2026-09-15', NOW(), NOW(), TRUE),
('Vitamin C 1000mg', 'Immune supplement', 4.00, 3, 1, '2027-03-20', NOW(), NOW(), TRUE),
('Vitamin B Complex', 'B vitamins', 3.25, 3, 2, '2027-06-15', NOW(), NOW(), TRUE),
('Lisinopril 10mg', 'Blood pressure', 8.75, 1, 2, '2026-11-30', NOW(), NOW(), TRUE)
ON CONFLICT (name) DO NOTHING;

-- Insert inventory only if drugs exist
INSERT INTO pharmacy_inventory (pharmacy_id, drug_id, quantity, min_threshold, max_threshold, last_updated, created_at)
SELECT p.id, d.id, q.qty, q.min_t, q.max_t, NOW(), NOW()
FROM (
    VALUES 
    (1, 1, 450, 100, 500),      -- Plenty in stock
    (1, 2, 950, 200, 1000),     -- Plenty in stock
    (1, 3, 50, 100, 800),       -- LOW STOCK (50 < 100)
    (1, 4, 80, 100, 250),       -- LOW STOCK (80 < 100)
    (1, 5, 30, 150, 450),       -- LOW STOCK (30 < 150)
    (1, 6, 280, 100, 300),      -- Plenty in stock
    (2, 1, 350, 100, 500),      -- Plenty in stock
    (2, 2, 750, 200, 1000),     -- Plenty in stock
    (3, 3, 90, 100, 350),       -- LOW STOCK (90 < 100)
    (3, 4, 60, 75, 200),        -- LOW STOCK (60 < 75)
    (3, 5, 120, 100, 250),      -- Plenty in stock
    (3, 6, 40, 100, 300)        -- LOW STOCK (40 < 100)
) AS q(pharm_id, drug_id, qty, min_t, max_t)
JOIN pharmacies p ON p.id = q.pharm_id
JOIN drugs d ON d.id = q.drug_id
ON CONFLICT (pharmacy_id, drug_id) DO NOTHING;
