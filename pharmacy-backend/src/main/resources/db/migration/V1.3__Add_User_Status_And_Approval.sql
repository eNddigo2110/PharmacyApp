-- V1.3__Add_User_Status_And_Approval.sql

-- Add status column to users table
ALTER TABLE users ADD COLUMN status VARCHAR(50) NOT NULL DEFAULT 'APPROVED';

-- Add approved_at column to track when user was approved
ALTER TABLE users ADD COLUMN approved_at TIMESTAMP;

-- Create an index on status for filtering pending users
CREATE INDEX idx_users_status ON users(status);

-- Update existing admin users to APPROVED status
UPDATE users SET status = 'APPROVED', approved_at = created_at WHERE role = 'ADMIN';

-- Update existing customer users to APPROVED status (for backward compatibility)
UPDATE users SET status = 'APPROVED', approved_at = created_at WHERE role = 'CUSTOMER';
