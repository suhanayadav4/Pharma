-- ==============================================================
-- PharmaGuard 360: Database Schema Version 4
-- Description: Smart Inventory, Batch-Level Traceability & Movement Ledger
-- ==============================================================

-- 1. Suppliers Table (Tenant Isolated)
CREATE TABLE IF NOT EXISTS suppliers (
    id VARCHAR(36) PRIMARY KEY,
    pharmacy_id VARCHAR(36) NOT NULL,
    name VARCHAR(150) NOT NULL,
    gstin VARCHAR(50),
    drug_license_no VARCHAR(100),
    contact_person VARCHAR(100),
    email VARCHAR(150),
    phone VARCHAR(30) NOT NULL,
    address TEXT,
    credit_period_days INT DEFAULT 30,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0,
    CONSTRAINT fk_sup_pharmacy FOREIGN KEY (pharmacy_id) REFERENCES pharmacies(id) ON DELETE CASCADE
);

-- 2. Inventory Batches Table (Tenant Isolated, Batch-Level Traceability)
CREATE TABLE IF NOT EXISTS inventory_batches (
    id VARCHAR(36) PRIMARY KEY,
    pharmacy_id VARCHAR(36) NOT NULL,
    medicine_id VARCHAR(36) NOT NULL,
    supplier_id VARCHAR(36),
    batch_number VARCHAR(100) NOT NULL,
    manufacturing_date DATE NOT NULL,
    expiry_date DATE NOT NULL,
    purchase_price DOUBLE PRECISION NOT NULL,
    mrp DOUBLE PRECISION NOT NULL,
    selling_price DOUBLE PRECISION NOT NULL,
    quantity_available INT NOT NULL DEFAULT 0,
    quantity_reserved INT NOT NULL DEFAULT 0,
    quantity_quarantined INT NOT NULL DEFAULT 0,
    storage_condition VARCHAR(100) DEFAULT 'ROOM_TEMPERATURE',
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE', -- ACTIVE, QUARANTINED, RECALLED, EXPIRED, DAMAGED
    rack_location VARCHAR(50),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0,
    CONSTRAINT fk_ib_pharmacy FOREIGN KEY (pharmacy_id) REFERENCES pharmacies(id) ON DELETE CASCADE,
    CONSTRAINT fk_ib_medicine FOREIGN KEY (medicine_id) REFERENCES medicines(id) ON DELETE RESTRICT,
    CONSTRAINT fk_ib_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(id) ON DELETE SET NULL
);

-- 3. Stock Movement Ledger (Immutable Transaction Ledger)
CREATE TABLE IF NOT EXISTS stock_movements (
    id VARCHAR(36) PRIMARY KEY,
    pharmacy_id VARCHAR(36) NOT NULL,
    batch_id VARCHAR(36) NOT NULL,
    medicine_id VARCHAR(36) NOT NULL,
    movement_type VARCHAR(50) NOT NULL, -- PURCHASE_INTAKE, SALE_DEDUCT, SALE_RETURN, SUPPLIER_RETURN, STOCK_ADJUSTMENT, RECALL_QUARANTINE, WRITE_OFF
    quantity INT NOT NULL,               -- Positive for addition, negative for deduction
    previous_quantity INT NOT NULL,
    new_quantity INT NOT NULL,
    reference_type VARCHAR(50),          -- PURCHASE_INVOICE, SALE_RECEIPT, RECALL_ORDER, RECONCILIATION
    reference_id VARCHAR(36),
    reason TEXT,
    performed_by VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    version BIGINT DEFAULT 0,
    CONSTRAINT fk_sm_pharmacy FOREIGN KEY (pharmacy_id) REFERENCES pharmacies(id) ON DELETE CASCADE,
    CONSTRAINT fk_sm_batch FOREIGN KEY (batch_id) REFERENCES inventory_batches(id) ON DELETE CASCADE,
    CONSTRAINT fk_sm_med FOREIGN KEY (medicine_id) REFERENCES medicines(id) ON DELETE CASCADE
);

-- 4. Purchases (Supplier Purchase Invoices)
CREATE TABLE IF NOT EXISTS purchases (
    id VARCHAR(36) PRIMARY KEY,
    pharmacy_id VARCHAR(36) NOT NULL,
    supplier_id VARCHAR(36) NOT NULL,
    invoice_number VARCHAR(100) NOT NULL,
    invoice_date DATE NOT NULL,
    total_amount DOUBLE PRECISION NOT NULL,
    tax_amount DOUBLE PRECISION DEFAULT 0.0,
    status VARCHAR(30) NOT NULL DEFAULT 'RECEIVED', -- DRAFT, RECEIVED, VERIFIED
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0,
    CONSTRAINT fk_pur_pharmacy FOREIGN KEY (pharmacy_id) REFERENCES pharmacies(id) ON DELETE CASCADE,
    CONSTRAINT fk_pur_supplier FOREIGN KEY (supplier_id) REFERENCES suppliers(id) ON DELETE RESTRICT
);

-- 5. Purchase Items
CREATE TABLE IF NOT EXISTS purchase_items (
    id VARCHAR(36) PRIMARY KEY,
    purchase_id VARCHAR(36) NOT NULL,
    medicine_id VARCHAR(36) NOT NULL,
    batch_number VARCHAR(100) NOT NULL,
    mfg_date DATE NOT NULL,
    exp_date DATE NOT NULL,
    quantity INT NOT NULL,
    purchase_price DOUBLE PRECISION NOT NULL,
    mrp DOUBLE PRECISION NOT NULL,
    total_amount DOUBLE PRECISION NOT NULL,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_pi_purchase FOREIGN KEY (purchase_id) REFERENCES purchases(id) ON DELETE CASCADE,
    CONSTRAINT fk_pi_medicine FOREIGN KEY (medicine_id) REFERENCES medicines(id) ON DELETE RESTRICT
);

-- Performance & Tenant Isolation Indices
CREATE INDEX IF NOT EXISTS idx_ib_pharmacy ON inventory_batches(pharmacy_id);
CREATE INDEX IF NOT EXISTS idx_ib_batch ON inventory_batches(batch_number);
CREATE INDEX IF NOT EXISTS idx_ib_expiry ON inventory_batches(expiry_date);
CREATE INDEX IF NOT EXISTS idx_ib_status ON inventory_batches(status);
CREATE INDEX IF NOT EXISTS idx_sm_pharmacy ON stock_movements(pharmacy_id);
CREATE INDEX IF NOT EXISTS idx_sm_batch ON stock_movements(batch_id);
CREATE INDEX IF NOT EXISTS idx_pur_pharmacy ON purchases(pharmacy_id);
CREATE INDEX IF NOT EXISTS idx_pur_invoice ON purchases(invoice_number);
