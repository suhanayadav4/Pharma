-- ==============================================================
-- PharmaGuard 360: Database Schema Version 14
-- Description:
--   1) Migrates V3/V8 baseline manufacturer & medicine IDs to valid 36-char UUIDs
--      so all JPA UUID repository queries (MedicineRepository, InventoryBatchRepository,
--      ExpiryRiskService, AiCopilotService) execute without UUID conversion errors.
--   2) Classifies a verified 72-medicine reference subset from V13 under the
--      Indian Drugs and Cosmetics Rules, 1945 & G.S.R. 588(E):
--        - SCHEDULE_H1 (12 entries: Alprazolam, Cefixime, Levofloxacin)
--        - SCHEDULE_H  (60 entries: Azithromycin, Amoxycillin, Ciprofloxacin, Lorazepam)
--      Remaining V13 entries stay GENERAL_PRESCRIPTION pending full verification.
-- ==============================================================

-- 1. Migrate legacy V3 manufacturer IDs to valid UUIDs
UPDATE manufacturers
SET name = name || ' (legacy)'
WHERE id IN ('mfg-cipla-001', 'mfg-sun-002', 'mfg-drreddy-003');

INSERT INTO manufacturers (id, name, license_no, country, created_at, created_by)
VALUES
    ('00000000-0000-0000-0000-000000000011', 'Cipla Ltd', 'MH-TZ-12345', 'India', CURRENT_TIMESTAMP, 'UUID_MIGRATION_V14'),
    ('00000000-0000-0000-0000-000000000012', 'Sun Pharma Laboratories Ltd', 'GJ-VAD-67890', 'India', CURRENT_TIMESTAMP, 'UUID_MIGRATION_V14'),
    ('00000000-0000-0000-0000-000000000013', 'Dr. Reddys Laboratories', 'TG-HYD-54321', 'India', CURRENT_TIMESTAMP, 'UUID_MIGRATION_V14');

-- 2. Migrate legacy V3 medicine IDs to valid UUIDs
INSERT INTO medicines (id, brand_name, generic_name, dosage_form, strength, uom, manufacturer_id, regulatory_schedule, is_narcotic, storage_condition, status, created_at, created_by)
VALUES
    ('00000000-0000-0000-0000-000000000101', 'Dolo 650', 'Paracetamol', 'TABLET', '650mg', 'mg', '00000000-0000-0000-0000-000000000012', 'OTC', FALSE, 'ROOM_TEMPERATURE', 'ACTIVE', CURRENT_TIMESTAMP, 'UUID_MIGRATION_V14'),
    ('00000000-0000-0000-0000-000000000102', 'Calpol 500', 'Paracetamol', 'TABLET', '500mg', 'mg', '00000000-0000-0000-0000-000000000012', 'OTC', FALSE, 'ROOM_TEMPERATURE', 'ACTIVE', CURRENT_TIMESTAMP, 'UUID_MIGRATION_V14'),
    ('00000000-0000-0000-0000-000000000103', 'Mox 500', 'Amoxicillin Trihydrate', 'CAPSULE', '500mg', 'mg', '00000000-0000-0000-0000-000000000012', 'SCHEDULE_H', FALSE, 'ROOM_TEMPERATURE', 'ACTIVE', CURRENT_TIMESTAMP, 'UUID_MIGRATION_V14'),
    ('00000000-0000-0000-0000-000000000104', 'Alprax 0.5', 'Alprazolam', 'TABLET', '0.5mg', 'mg', '00000000-0000-0000-0000-000000000011', 'SCHEDULE_H1', FALSE, 'ROOM_TEMPERATURE', 'ACTIVE', CURRENT_TIMESTAMP, 'UUID_MIGRATION_V14'),
    ('00000000-0000-0000-0000-000000000105', 'Azithral 500', 'Azithromycin', 'TABLET', '500mg', 'mg', '00000000-0000-0000-0000-000000000013', 'SCHEDULE_H', FALSE, 'ROOM_TEMPERATURE', 'ACTIVE', CURRENT_TIMESTAMP, 'UUID_MIGRATION_V14');

UPDATE inventory_batches SET medicine_id = '00000000-0000-0000-0000-000000000101' WHERE medicine_id = 'med-dolo-001';
UPDATE inventory_batches SET medicine_id = '00000000-0000-0000-0000-000000000102' WHERE medicine_id = 'med-calpol-002';
UPDATE inventory_batches SET medicine_id = '00000000-0000-0000-0000-000000000103' WHERE medicine_id = 'med-mox-003';
UPDATE inventory_batches SET medicine_id = '00000000-0000-0000-0000-000000000104' WHERE medicine_id = 'med-alpra-004';
UPDATE inventory_batches SET medicine_id = '00000000-0000-0000-0000-000000000105' WHERE medicine_id = 'med-azith-005';

UPDATE stock_movements SET medicine_id = '00000000-0000-0000-0000-000000000101' WHERE medicine_id = 'med-dolo-001';
UPDATE stock_movements SET medicine_id = '00000000-0000-0000-0000-000000000102' WHERE medicine_id = 'med-calpol-002';
UPDATE stock_movements SET medicine_id = '00000000-0000-0000-0000-000000000103' WHERE medicine_id = 'med-mox-003';
UPDATE stock_movements SET medicine_id = '00000000-0000-0000-0000-000000000104' WHERE medicine_id = 'med-alpra-004';
UPDATE stock_movements SET medicine_id = '00000000-0000-0000-0000-000000000105' WHERE medicine_id = 'med-azith-005';

DELETE FROM medicines WHERE id IN ('med-dolo-001', 'med-calpol-002', 'med-mox-003', 'med-alpra-004', 'med-azith-005');
DELETE FROM manufacturers WHERE id IN ('mfg-cipla-001', 'mfg-sun-002', 'mfg-drreddy-003');

-- 3. Classify verified Schedule H1 & Schedule H reference subset from V13
UPDATE medicines
SET regulatory_schedule = 'SCHEDULE_H1', updated_at = CURRENT_TIMESTAMP, updated_by = 'SCHEDULE_VERIFICATION_V14'
WHERE created_by = 'INDIAN_MED_DATASET_MIT'
  AND (LOWER(generic_name) LIKE '%alprazolam%'
    OR LOWER(generic_name) LIKE '%cefixime%'
    OR LOWER(generic_name) LIKE '%levofloxacin%');

UPDATE medicines
SET regulatory_schedule = 'SCHEDULE_H', updated_at = CURRENT_TIMESTAMP, updated_by = 'SCHEDULE_VERIFICATION_V14'
WHERE created_by = 'INDIAN_MED_DATASET_MIT'
  AND regulatory_schedule = 'GENERAL_PRESCRIPTION'
  AND (LOWER(generic_name) LIKE '%azithromycin%'
    OR LOWER(generic_name) LIKE '%amoxycillin%'
    OR LOWER(generic_name) LIKE '%ciprofloxacin%'
    OR LOWER(generic_name) LIKE '%lorazepam%');

-- 4. Ensure prescriptions table matches AuditableEntity (updated_by)
ALTER TABLE prescriptions ADD COLUMN IF NOT EXISTS updated_by VARCHAR(100);

