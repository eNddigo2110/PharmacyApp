-- V1.2__Update_Inventory_Low_Stock.sql
-- Update existing inventory items to include low stock items for testing

UPDATE pharmacy_inventory 
SET quantity = 50 
WHERE pharmacy_id = 1 AND drug_id = 3;  -- Vitamin C: 50 < 100

UPDATE pharmacy_inventory 
SET quantity = 80 
WHERE pharmacy_id = 1 AND drug_id = 4;  -- Vitamin B: 80 < 100

UPDATE pharmacy_inventory 
SET quantity = 30, min_threshold = 150
WHERE pharmacy_id = 1 AND drug_id = 5;  -- Lisinopril: 30 < 150

UPDATE pharmacy_inventory 
SET quantity = 90 
WHERE pharmacy_id = 3 AND drug_id = 3;  -- Aspirin: 90 < 100

UPDATE pharmacy_inventory 
SET quantity = 60 
WHERE pharmacy_id = 3 AND drug_id = 4;  -- Vitamin C: 60 < 75

UPDATE pharmacy_inventory 
SET quantity = 40 
WHERE pharmacy_id = 3 AND drug_id = 6;  -- Lisinopril: 40 < 100
