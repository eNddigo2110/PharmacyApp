-- V1.6__Create_Auto_Reorder_System_Tables.sql
-- Creates tables for the auto-reorder scheduler system

-- SupplierOrder Table
CREATE TABLE IF NOT EXISTS supplier_orders (
    id BIGSERIAL PRIMARY KEY,
    supplier_id BIGINT NOT NULL,
    pharmacy_id BIGINT NOT NULL,
    drug_id BIGINT NOT NULL,
    quantity INTEGER NOT NULL,
    unit_price NUMERIC(10, 2) NOT NULL,
    total_price NUMERIC(12, 2) NOT NULL,
    order_date TIMESTAMP NOT NULL,
    expected_delivery_date TIMESTAMP,
    actual_delivery_date TIMESTAMP,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    order_type VARCHAR(50) NOT NULL DEFAULT 'MANUAL',
    notes TEXT,
    tracking_number VARCHAR(255),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,

    -- Foreign keys
    CONSTRAINT fk_supplier_order_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(id) ON DELETE RESTRICT,
    CONSTRAINT fk_supplier_order_pharmacy FOREIGN KEY (pharmacy_id) REFERENCES pharmacies(id) ON DELETE RESTRICT,
    CONSTRAINT fk_supplier_order_drug FOREIGN KEY (drug_id) REFERENCES drugs(id) ON DELETE RESTRICT
);

-- Indexes for SupplierOrder queries
CREATE INDEX idx_supplier_order_status_type ON supplier_orders(status, order_type);
CREATE INDEX idx_supplier_order_pharmacy ON supplier_orders(pharmacy_id);
CREATE INDEX idx_supplier_order_supplier ON supplier_orders(supplier_id);
CREATE INDEX idx_supplier_order_drug ON supplier_orders(drug_id);
CREATE INDEX idx_supplier_order_created ON supplier_orders(created_at);
CREATE INDEX idx_supplier_order_status ON supplier_orders(status);
CREATE INDEX idx_supplier_order_date_range ON supplier_orders(order_date, pharmacy_id);
CREATE INDEX idx_supplier_order_tracking ON supplier_orders(tracking_number);

-- ReorderPoint Table
CREATE TABLE IF NOT EXISTS reorder_points (
    id BIGSERIAL PRIMARY KEY,
    pharmacy_id BIGINT NOT NULL,
    drug_id BIGINT NOT NULL,
    supplier_id BIGINT NOT NULL,
    reorder_quantity INTEGER NOT NULL,
    preferred_order_quantity INTEGER NOT NULL,
    lead_time_days INTEGER NOT NULL DEFAULT 3,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    last_auto_order_date TIMESTAMP,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,

    -- Foreign keys
    CONSTRAINT fk_reorder_point_pharmacy FOREIGN KEY (pharmacy_id) REFERENCES pharmacies(id) ON DELETE CASCADE,
    CONSTRAINT fk_reorder_point_drug FOREIGN KEY (drug_id) REFERENCES drugs(id) ON DELETE CASCADE,
    CONSTRAINT fk_reorder_point_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(id) ON DELETE RESTRICT,

    -- Unique constraint - only one active reorder for (pharmacy, drug, supplier)
    CONSTRAINT uk_reorder_point_unique UNIQUE (pharmacy_id, drug_id, supplier_id)
);

-- Indexes for ReorderPoint queries
CREATE INDEX idx_reorder_point_drug_supplier ON reorder_points(drug_id, supplier_id);
CREATE INDEX idx_reorder_point_active ON reorder_points(is_active);
CREATE INDEX idx_reorder_point_pharmacy ON reorder_points(pharmacy_id);
CREATE INDEX idx_reorder_point_drug ON reorder_points(drug_id);
CREATE INDEX idx_reorder_point_last_order ON reorder_points(last_auto_order_date);
CREATE INDEX idx_reorder_point_pharmacy_drug ON reorder_points(pharmacy_id, drug_id);

-- Comments for documentation
COMMENT ON TABLE supplier_orders IS 'Tracks supplier purchase orders - both manual and automatic reorders';
COMMENT ON COLUMN supplier_orders.order_type IS 'Type of order: MANUAL (created by admin), AUTOMATIC (created by scheduler)';
COMMENT ON COLUMN supplier_orders.status IS 'Order status: PENDING, CONFIRMED, SHIPPED, DELIVERED, CANCELLED';

COMMENT ON TABLE reorder_points IS 'Configuration for automatic reordering - defines when and how much to order';
COMMENT ON COLUMN reorder_points.reorder_quantity IS 'Inventory threshold - when stock falls below this, a reorder is triggered';
COMMENT ON COLUMN reorder_points.preferred_order_quantity IS 'How much to order when reorder is triggered';
COMMENT ON COLUMN reorder_points.lead_time_days IS 'Expected delivery time in days from supplier';
COMMENT ON COLUMN reorder_points.is_active IS 'Whether auto-reordering is enabled for this drug at this pharmacy';
COMMENT ON COLUMN reorder_points.last_auto_order_date IS 'Timestamp of last automatically created order (prevents duplicate orders)';
