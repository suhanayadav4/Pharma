-- ==============================================================
-- PharmaGuard 360: Database Schema Version 5
-- Description: DrugTrace (Recalls), RxCheck (Prescriptions) & H1 Register
-- ==============================================================

-- 1. Regulatory Recall Notices (DrugTrace)
CREATE TABLE IF NOT EXISTS regulatory_notices (
    id VARCHAR(36) PRIMARY KEY,
    notice_number VARCHAR(100) NOT NULL UNIQUE,
    issuing_authority VARCHAR(150) NOT NULL, -- e.g. CDSCO, State FDA
    title VARCHAR(200) NOT NULL,
    description TEXT NOT NULL,
    issue_date DATE NOT NULL,
    medicine_name VARCHAR(150) NOT NULL,
    affected_batches TEXT NOT NULL, -- Comma-separated or JSON list of batches
    severity VARCHAR(50) NOT NULL DEFAULT 'HIGH', -- CRITICAL, HIGH, MEDIUM
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL,
    created_by VARCHAR(100)
);

-- 2. Recalled Batches Registry
CREATE TABLE IF NOT EXISTS recalled_batches (
    id VARCHAR(36) PRIMARY KEY,
    notice_id VARCHAR(36) NOT NULL,
    pharmacy_id VARCHAR(36) NOT NULL,
    batch_id VARCHAR(36) NOT NULL,
    batch_number VARCHAR(100) NOT NULL,
    recall_status VARCHAR(50) NOT NULL DEFAULT 'QUARANTINED', -- QUARANTINED, RETURNED_TO_MFG, DESTROYED
    units_isolated INT NOT NULL DEFAULT 0,
    action_taken TEXT,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    CONSTRAINT fk_rb_notice FOREIGN KEY (notice_id) REFERENCES regulatory_notices(id) ON DELETE CASCADE,
    CONSTRAINT fk_rb_pharmacy FOREIGN KEY (pharmacy_id) REFERENCES pharmacies(id) ON DELETE CASCADE,
    CONSTRAINT fk_rb_batch FOREIGN KEY (batch_id) REFERENCES inventory_batches(id) ON DELETE CASCADE
);

-- 3. Prescriptions (RxCheck)
CREATE TABLE IF NOT EXISTS prescriptions (
    id VARCHAR(36) PRIMARY KEY,
    pharmacy_id VARCHAR(36) NOT NULL,
    patient_name VARCHAR(150) NOT NULL,
    patient_phone VARCHAR(30),
    patient_address TEXT,
    doctor_name VARCHAR(150) NOT NULL,
    doctor_reg_no VARCHAR(100) NOT NULL,
    doctor_clinic VARCHAR(200),
    prescription_date DATE NOT NULL,
    file_url VARCHAR(255),
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING_VERIFICATION', -- PENDING_VERIFICATION, VERIFIED, REJECTED, DISPENSED
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    version BIGINT DEFAULT 0,
    CONSTRAINT fk_rx_pharmacy FOREIGN KEY (pharmacy_id) REFERENCES pharmacies(id) ON DELETE CASCADE
);

-- 4. Prescription Items
CREATE TABLE IF NOT EXISTS prescription_items (
    id VARCHAR(36) PRIMARY KEY,
    prescription_id VARCHAR(36) NOT NULL,
    medicine_id VARCHAR(36) NOT NULL,
    dosage_instructions VARCHAR(200) NOT NULL,
    quantity_prescribed INT NOT NULL,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_rxi_rx FOREIGN KEY (prescription_id) REFERENCES prescriptions(id) ON DELETE CASCADE,
    CONSTRAINT fk_rxi_med FOREIGN KEY (medicine_id) REFERENCES medicines(id) ON DELETE RESTRICT
);

-- 5. Prescription Pharmacist Verifications
CREATE TABLE IF NOT EXISTS prescription_verifications (
    id VARCHAR(36) PRIMARY KEY,
    prescription_id VARCHAR(36) NOT NULL,
    pharmacist_id VARCHAR(36) NOT NULL,
    pharmacist_name VARCHAR(150) NOT NULL,
    status VARCHAR(50) NOT NULL, -- VERIFIED, REJECTED
    verification_notes TEXT,
    verified_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_rxv_rx FOREIGN KEY (prescription_id) REFERENCES prescriptions(id) ON DELETE CASCADE
);

-- 6. Schedule H1 Dispensing Register (Statutory Compliance under Drugs & Cosmetics Rules)
CREATE TABLE IF NOT EXISTS h1_dispensing_register (
    id VARCHAR(36) PRIMARY KEY,
    pharmacy_id VARCHAR(36) NOT NULL,
    prescription_id VARCHAR(36) NOT NULL,
    medicine_id VARCHAR(36) NOT NULL,
    batch_id VARCHAR(36) NOT NULL,
    patient_name VARCHAR(150) NOT NULL,
    patient_address TEXT NOT NULL,
    doctor_name VARCHAR(150) NOT NULL,
    doctor_address TEXT NOT NULL,
    drug_name VARCHAR(150) NOT NULL,
    batch_number VARCHAR(100) NOT NULL,
    quantity INT NOT NULL,
    dispensing_date DATE NOT NULL,
    dispensed_by VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_h1_pharmacy FOREIGN KEY (pharmacy_id) REFERENCES pharmacies(id) ON DELETE CASCADE,
    CONSTRAINT fk_h1_rx FOREIGN KEY (prescription_id) REFERENCES prescriptions(id) ON DELETE CASCADE,
    CONSTRAINT fk_h1_batch FOREIGN KEY (batch_id) REFERENCES inventory_batches(id) ON DELETE RESTRICT
);

CREATE INDEX IF NOT EXISTS idx_rb_pharmacy ON recalled_batches(pharmacy_id);
CREATE INDEX IF NOT EXISTS idx_rx_pharmacy ON prescriptions(pharmacy_id);
CREATE INDEX IF NOT EXISTS idx_rx_status ON prescriptions(status);
CREATE INDEX IF NOT EXISTS idx_h1_pharmacy ON h1_dispensing_register(pharmacy_id);
CREATE INDEX IF NOT EXISTS idx_h1_date ON h1_dispensing_register(dispensing_date);
