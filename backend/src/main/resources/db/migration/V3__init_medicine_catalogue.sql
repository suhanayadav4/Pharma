-- ==============================================================
-- PharmaGuard 360: Database Schema Version 3
-- Description: Master Medicine Catalogue & Identity Resolution Engine
-- ==============================================================

-- 1. Pharmaceutical Manufacturers
CREATE TABLE IF NOT EXISTS manufacturers (
    id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(150) NOT NULL UNIQUE,
    license_no VARCHAR(100),
    country VARCHAR(100) DEFAULT 'India',
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0
);

-- 2. Master Medicine Catalogue
CREATE TABLE IF NOT EXISTS medicines (
    id VARCHAR(36) PRIMARY KEY,
    brand_name VARCHAR(150) NOT NULL,
    generic_name VARCHAR(200) NOT NULL,
    dosage_form VARCHAR(50) NOT NULL, -- TABLET, CAPSULE, SYRUP, INJECTION, OINTMENT
    strength VARCHAR(50) NOT NULL,    -- 500mg, 250mg/5ml, 10mg
    uom VARCHAR(20) DEFAULT 'mg',
    manufacturer_id VARCHAR(36),
    regulatory_schedule VARCHAR(50) NOT NULL DEFAULT 'OTC', -- OTC, SCHEDULE_H, SCHEDULE_H1, SCHEDULE_X
    is_narcotic BOOLEAN NOT NULL DEFAULT FALSE,
    storage_condition VARCHAR(100) DEFAULT 'ROOM_TEMPERATURE', -- ROOM_TEMPERATURE, REFRIGERATED (2-8C)
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0,
    CONSTRAINT fk_med_mfg FOREIGN KEY (manufacturer_id) REFERENCES manufacturers(id) ON DELETE SET NULL
);

-- 3. Medicine Aliases (Brands, alternate spellings, packaging variants)
CREATE TABLE IF NOT EXISTS medicine_aliases (
    id VARCHAR(36) PRIMARY KEY,
    medicine_id VARCHAR(36) NOT NULL,
    alias_name VARCHAR(150) NOT NULL,
    alias_type VARCHAR(50) DEFAULT 'BRAND_VARIANT',
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_alias_med FOREIGN KEY (medicine_id) REFERENCES medicines(id) ON DELETE CASCADE
);

-- 4. Medicine Identity Resolution Review Queue
CREATE TABLE IF NOT EXISTS medicine_review_queue (
    id VARCHAR(36) PRIMARY KEY,
    incoming_name VARCHAR(150) NOT NULL,
    incoming_generic VARCHAR(200),
    incoming_strength VARCHAR(50),
    matched_medicine_id VARCHAR(36),
    match_score DOUBLE PRECISION NOT NULL,
    match_reason TEXT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING', -- PENDING, APPROVED_MERGE, REJECTED_AS_NEW
    reviewed_by VARCHAR(100),
    reviewed_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_rev_med FOREIGN KEY (matched_medicine_id) REFERENCES medicines(id) ON DELETE SET NULL
);

CREATE INDEX IF NOT EXISTS idx_med_brand ON medicines(brand_name);
CREATE INDEX IF NOT EXISTS idx_med_generic ON medicines(generic_name);
CREATE INDEX IF NOT EXISTS idx_med_schedule ON medicines(regulatory_schedule);
CREATE INDEX IF NOT EXISTS idx_rev_status ON medicine_review_queue(status);

-- Seed Sample Manufacturers
INSERT INTO manufacturers (id, name, license_no, country, created_at)
VALUES 
    ('mfg-cipla-001', 'Cipla Ltd', 'MH-TZ-12345', 'India', CURRENT_TIMESTAMP),
    ('mfg-sun-002', 'Sun Pharma Laboratories Ltd', 'GJ-VAD-67890', 'India', CURRENT_TIMESTAMP),
    ('mfg-drreddy-003', 'Dr. Reddys Laboratories', 'TG-HYD-54321', 'India', CURRENT_TIMESTAMP);

-- Seed Baseline Master Medicines
INSERT INTO medicines (id, brand_name, generic_name, dosage_form, strength, uom, manufacturer_id, regulatory_schedule, is_narcotic, storage_condition, status, created_at)
VALUES 
    ('med-dolo-001', 'Dolo 650', 'Paracetamol', 'TABLET', '650mg', 'mg', 'mfg-sun-002', 'OTC', FALSE, 'ROOM_TEMPERATURE', 'ACTIVE', CURRENT_TIMESTAMP),
    ('med-calpol-002', 'Calpol 500', 'Paracetamol', 'TABLET', '500mg', 'mg', 'mfg-sun-002', 'OTC', FALSE, 'ROOM_TEMPERATURE', 'ACTIVE', CURRENT_TIMESTAMP),
    ('med-mox-003', 'Mox 500', 'Amoxicillin Trihydrate', 'CAPSULE', '500mg', 'mg', 'mfg-sun-002', 'SCHEDULE_H', FALSE, 'ROOM_TEMPERATURE', 'ACTIVE', CURRENT_TIMESTAMP),
    ('med-alpra-004', 'Alprax 0.5', 'Alprazolam', 'TABLET', '0.5mg', 'mg', 'mfg-cipla-001', 'SCHEDULE_H1', FALSE, 'ROOM_TEMPERATURE', 'ACTIVE', CURRENT_TIMESTAMP),
    ('med-azith-005', 'Azithral 500', 'Azithromycin', 'TABLET', '500mg', 'mg', 'mfg-drreddy-003', 'SCHEDULE_H', FALSE, 'ROOM_TEMPERATURE', 'ACTIVE', CURRENT_TIMESTAMP);
