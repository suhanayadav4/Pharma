ALTER TABLE users ADD COLUMN IF NOT EXISTS global_role VARCHAR(50);
ALTER TABLE users ADD COLUMN IF NOT EXISTS manufacturer_id VARCHAR(36);

INSERT INTO roles (id, name, description, created_at)
SELECT 'role-customer-006', 'ROLE_CUSTOMER', 'Customer using public pharmacy discovery and availability', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ROLE_CUSTOMER');

INSERT INTO roles (id, name, description, created_at)
SELECT 'role-manufacturer-007', 'ROLE_MANUFACTURER', 'Verified manufacturer with scoped batch traceability', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ROLE_MANUFACTURER');

INSERT INTO roles (id, name, description, created_at)
SELECT 'role-manufacturer-pending-008', 'ROLE_MANUFACTURER_PENDING', 'Manufacturer account awaiting platform review', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ROLE_MANUFACTURER_PENDING');

INSERT INTO roles (id, name, description, created_at)
SELECT 'role-manufacturer-rejected-009', 'ROLE_MANUFACTURER_REJECTED', 'Manufacturer account rejected by platform review', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ROLE_MANUFACTURER_REJECTED');

UPDATE users
SET global_role = 'ROLE_SYSTEM_ADMIN'
WHERE email = 'admin@pharmaguard.local'
  AND EXISTS (
      SELECT 1
      FROM pharmacy_users
      WHERE pharmacy_users.user_id = users.id
        AND pharmacy_users.role_name = 'ROLE_PHARMACY_ADMIN'
  );