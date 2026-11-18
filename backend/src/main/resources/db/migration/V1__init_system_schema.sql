-- ==============================================================
-- PharmaGuard 360: Database Schema Version 1 (Baseline)
-- Description: System Metadata and Audit Logging Infrastructure
-- ==============================================================

-- System Metadata Table: Tracks platform operational states & build telemetry
CREATE TABLE IF NOT EXISTS system_metadata (
    id VARCHAR(36) PRIMARY KEY,
    key_name VARCHAR(100) NOT NULL UNIQUE,
    key_value TEXT NOT NULL,
    description VARCHAR(255),
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);

-- Core Audit Logs Table: Implements Section 6D of Technical Specification
-- Captures an immutable trail of system actions, tenant identity, and data changes
CREATE TABLE IF NOT EXISTS audit_logs (
    id VARCHAR(36) PRIMARY KEY,
    pharmacy_id VARCHAR(36),
    user_id VARCHAR(36),
    user_email VARCHAR(150),
    action VARCHAR(100) NOT NULL,
    entity_name VARCHAR(100) NOT NULL,
    entity_id VARCHAR(36),
    previous_state TEXT,
    new_state TEXT,
    client_ip VARCHAR(50),
    created_at TIMESTAMP NOT NULL,
    created_by VARCHAR(100),
    version BIGINT DEFAULT 0
);

-- Indices for rapid tenant-isolated audit log querying
CREATE INDEX IF NOT EXISTS idx_audit_pharmacy_id ON audit_logs(pharmacy_id);
CREATE INDEX IF NOT EXISTS idx_audit_action ON audit_logs(action);
CREATE INDEX IF NOT EXISTS idx_audit_created_at ON audit_logs(created_at);

-- Insert baseline platform configuration entry
INSERT INTO system_metadata (id, key_name, key_value, description, created_at)
VALUES ('00000000-0000-0000-0000-000000000001', 'PLATFORM_VERSION', '1.0.0', 'PharmaGuard 360 Core Engine Initial Release', CURRENT_TIMESTAMP);
