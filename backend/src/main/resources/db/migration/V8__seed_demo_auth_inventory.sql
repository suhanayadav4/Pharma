-- Demo tenant, accounts, and operational seed data for an immediately usable project
INSERT INTO pharmacies (id, name, license_number, contact_email, contact_phone, address, city, state, postal_code, status, created_at, updated_at, version)
VALUES
('10000000-0000-0000-0000-000000000001', 'PharmaGuard Central Pharmacy', 'MH-PHARM-360-001', 'central@pharmaguard.local', '+91-9876543210', '360 Health Plaza', 'Pune', 'Maharashtra', '411001', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

INSERT INTO users (id, email, password_hash, full_name, phone, active, created_at, updated_at, version)
VALUES
('20000000-0000-0000-0000-000000000001', 'admin@pharmaguard.local', '$2a$12$gX76FMrWz0o9MfDEaoYyye9L3Y3.2i.yoZwnWnEtHRqfKcTVOp45i', 'Dr. Asha Mehta', '+91-9876543211', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
('20000000-0000-0000-0000-000000000002', 'staff@pharmaguard.local', '$2b$12$.vC9aM4.bc9oB.PfR0ZK9.dz0yvSfue55Vy5zY.8XXbkDWdmMh62y', 'Rohan Sharma', '+91-9876543212', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

INSERT INTO pharmacy_users (id, pharmacy_id, user_id, role_name, is_primary_branch, created_at)
VALUES
('30000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000001', '20000000-0000-0000-0000-000000000001', 'ROLE_PHARMACY_ADMIN', TRUE, CURRENT_TIMESTAMP),
('30000000-0000-0000-0000-000000000002', '10000000-0000-0000-0000-000000000001', '20000000-0000-0000-0000-000000000002', 'ROLE_STAFF', TRUE, CURRENT_TIMESTAMP);

INSERT INTO suppliers (id, pharmacy_id, name, gstin, drug_license_no, contact_person, email, phone, address, credit_period_days, status, created_at, updated_at, version)
VALUES
('40000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000001', 'Central Pharma Distributors', '27AAACC1234A1Z5', 'DL-MH-3601', 'Vikas Patel', 'sales@centralpharma.example', '+91-9123456780', 'MIDC, Pune', 30, 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

INSERT INTO inventory_batches (id, pharmacy_id, medicine_id, supplier_id, batch_number, manufacturing_date, expiry_date, purchase_price, mrp, selling_price, quantity_available, quantity_reserved, quantity_quarantined, storage_condition, status, rack_location, created_at, updated_at, version)
VALUES
('50000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000001', 'med-dolo-001', '40000000-0000-0000-0000-000000000001', 'DOLO-D2601', CAST(CURRENT_DATE - INTERVAL '6' MONTH AS DATE), CAST(CURRENT_DATE + INTERVAL '2' MONTH AS DATE), 28.50, 38.20, 38.20, 240, 0, 0, 'ROOM_TEMPERATURE', 'ACTIVE', 'A-01', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
('50000000-0000-0000-0000-000000000002', '10000000-0000-0000-0000-000000000001', 'med-mox-003', '40000000-0000-0000-0000-000000000001', 'MOX-M2602', CAST(CURRENT_DATE - INTERVAL '4' MONTH AS DATE), CAST(CURRENT_DATE + INTERVAL '8' MONTH AS DATE), 72.00, 96.50, 96.50, 96, 0, 0, 'ROOM_TEMPERATURE', 'ACTIVE', 'B-04', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0),
('50000000-0000-0000-0000-000000000003', '10000000-0000-0000-0000-000000000001', 'med-alpra-004', '40000000-0000-0000-0000-000000000001', 'ALP-H12603', CAST(CURRENT_DATE - INTERVAL '3' MONTH AS DATE), CAST(CURRENT_DATE + INTERVAL '14' MONTH AS DATE), 58.00, 78.00, 78.00, 42, 0, 0, 'ROOM_TEMPERATURE', 'ACTIVE', 'C-12', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 0);

INSERT INTO stock_movements (id, pharmacy_id, batch_id, medicine_id, movement_type, quantity, previous_quantity, new_quantity, reference_type, reference_id, reason, performed_by, created_at, version)
VALUES
('60000000-0000-0000-0000-000000000001', '10000000-0000-0000-0000-000000000001', '50000000-0000-0000-0000-000000000001', 'med-dolo-001', 'PURCHASE_INTAKE', 240, 0, 240, 'PURCHASE_INVOICE', 'DEMO-INV-001', 'Initial demo inventory', 'System', CURRENT_TIMESTAMP, 0),
('60000000-0000-0000-0000-000000000002', '10000000-0000-0000-0000-000000000001', '50000000-0000-0000-0000-000000000002', 'med-mox-003', 'PURCHASE_INTAKE', 96, 0, 96, 'PURCHASE_INVOICE', 'DEMO-INV-002', 'Initial demo inventory', 'System', CURRENT_TIMESTAMP, 0),
('60000000-0000-0000-0000-000000000003', '10000000-0000-0000-0000-000000000001', '50000000-0000-0000-0000-000000000003', 'med-alpra-004', 'PURCHASE_INTAKE', 42, 0, 42, 'PURCHASE_INVOICE', 'DEMO-INV-003', 'Initial demo inventory', 'System', CURRENT_TIMESTAMP, 0);
