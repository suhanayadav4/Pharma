-- ==============================================================
-- PharmaGuard 360: Database Schema Version 2
-- Description: Authentication, RBAC Roles, and Pharmacy Multi-Tenancy
-- ==============================================================

-- 1. Pharmacies (Independent Tenant Organizations)
CREATE TABLE IF NOT EXISTS pharmacies (
    id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    license_number VARCHAR(100) NOT NULL UNIQUE,
    contact_email VARCHAR(150) NOT NULL,
    contact_phone VARCHAR(30) NOT NULL,
    address TEXT NOT NULL,
    city VARCHAR(100) NOT NULL,
    state VARCHAR(100) NOT NULL,
    postal_code VARCHAR(20) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0
);

-- 2. System RBAC Roles
CREATE TABLE IF NOT EXISTS roles (
    id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL
);

-- Seed Standard Pharmacy Roles
INSERT INTO roles (id, name, description, created_at)
VALUES 
    ('role-sysadmin-001', 'ROLE_SYSTEM_ADMIN', 'Platform Administrator with global oversight', CURRENT_TIMESTAMP),
    ('role-pharmadmin-002', 'ROLE_PHARMACY_ADMIN', 'Pharmacy Branch Admin managing users, settings, and inventory', CURRENT_TIMESTAMP),
    ('role-pharmacist-003', 'ROLE_PHARMACIST', 'Licensed Pharmacist authorized for verification and dispensing', CURRENT_TIMESTAMP),
    ('role-staff-004', 'ROLE_STAFF', 'Pharmacy Counter Staff performing sales and physical inventory counts', CURRENT_TIMESTAMP),
    ('role-auditor-005', 'ROLE_AUDITOR', 'Regulatory Compliance Officer with read-only inspection access', CURRENT_TIMESTAMP);

-- 3. Users Table
CREATE TABLE IF NOT EXISTS users (
    id VARCHAR(36) PRIMARY KEY,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    phone VARCHAR(30),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP,
    created_by VARCHAR(100),
    updated_by VARCHAR(100),
    version BIGINT DEFAULT 0
);

-- 4. Pharmacy Users (Multi-Tenancy Mapping & Assigned Roles)
CREATE TABLE IF NOT EXISTS pharmacy_users (
    id VARCHAR(36) PRIMARY KEY,
    pharmacy_id VARCHAR(36) NOT NULL,
    user_id VARCHAR(36) NOT NULL,
    role_name VARCHAR(50) NOT NULL,
    is_primary_branch BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL,
    created_by VARCHAR(100),
    CONSTRAINT fk_pu_pharmacy FOREIGN KEY (pharmacy_id) REFERENCES pharmacies(id) ON DELETE CASCADE,
    CONSTRAINT fk_pu_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE INDEX IF NOT EXISTS idx_pu_pharmacy ON pharmacy_users(pharmacy_id);
CREATE INDEX IF NOT EXISTS idx_pu_user ON pharmacy_users(user_id);
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
