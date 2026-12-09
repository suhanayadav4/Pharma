ALTER TABLE users ADD COLUMN IF NOT EXISTS pending_pharmacy_id VARCHAR(36);
ALTER TABLE users ADD COLUMN IF NOT EXISTS pharmacist_license VARCHAR(100);

INSERT INTO roles (id, name, description, created_at)
SELECT 'role-pharmacist-pending-010', 'ROLE_PHARMACIST_PENDING', 'Pharmacist application awaiting review', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ROLE_PHARMACIST_PENDING');

INSERT INTO roles (id, name, description, created_at)
SELECT 'role-pharmacist-rejected-011', 'ROLE_PHARMACIST_REJECTED', 'Pharmacist application rejected after review', CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM roles WHERE name = 'ROLE_PHARMACIST_REJECTED');
