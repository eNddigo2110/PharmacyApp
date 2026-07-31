-- Fix: Update admin user status to APPROVED and set approvedAt timestamp
UPDATE users 
SET status = 'APPROVED', 
    approved_at = CURRENT_TIMESTAMP 
WHERE email = 'admin@pharmacy.com' AND status = 'PENDING';
