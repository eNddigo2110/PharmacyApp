-- V1.5__Create_Notifications_Table.sql
-- Creates the notifications table to store notification history

CREATE TABLE IF NOT EXISTS notifications (
    id BIGSERIAL PRIMARY KEY,
    message_type VARCHAR(50) NOT NULL,
    content TEXT NOT NULL,
    severity VARCHAR(20) NOT NULL,
    source_user_id BIGINT,
    target_user_id BIGINT,
    drug_id BIGINT,
    pharmacy_id BIGINT,
    order_id BIGINT,
    read_status BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    read_at TIMESTAMP,
    metadata TEXT
);

-- Create indexes for better query performance
CREATE INDEX idx_notification_target_user ON notifications(target_user_id);
CREATE INDEX idx_notification_created_at ON notifications(created_at);
CREATE INDEX idx_notification_read_status ON notifications(read_status);
CREATE INDEX idx_notification_type ON notifications(message_type);
CREATE INDEX idx_notification_severity ON notifications(severity);
CREATE INDEX idx_notification_drug ON notifications(drug_id);
CREATE INDEX idx_notification_pharmacy ON notifications(pharmacy_id);
CREATE INDEX idx_notification_order ON notifications(order_id);
CREATE INDEX idx_notification_source_user ON notifications(source_user_id);
CREATE INDEX idx_notification_created_read ON notifications(created_at, read_status);

-- Add comment for documentation
COMMENT ON TABLE notifications IS 'Stores notification history for audit and user retrieval';
COMMENT ON COLUMN notifications.message_type IS 'Type of notification: INVENTORY_ALERT, ORDER_STATUS, ADMIN_NOTIFICATION, SYSTEM_ALERT, STOCK_WARNING, DELIVERY_UPDATE';
COMMENT ON COLUMN notifications.severity IS 'Severity level: CRITICAL, HIGH, NORMAL, LOW, INFO';
