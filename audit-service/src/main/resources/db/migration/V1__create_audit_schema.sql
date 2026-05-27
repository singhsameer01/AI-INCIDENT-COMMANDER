CREATE SCHEMA IF NOT EXISTS audit;

CREATE TABLE IF NOT EXISTS audit.audit_records (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    event_type VARCHAR(100) NOT NULL,
    actor_id VARCHAR(255),
    actor_role VARCHAR(100),
    action VARCHAR(255) NOT NULL,
    resource_type VARCHAR(100),
    resource_id VARCHAR(255),
    incident_id VARCHAR(255),
    ip_address VARCHAR(45),
    user_agent VARCHAR(500),
    request_id VARCHAR(255),
    payload_before TEXT,
    payload_after TEXT,
    metadata TEXT,
    occurred_at TIMESTAMP WITH TIME ZONE NOT NULL,
    record_hash VARCHAR(64) NOT NULL,
    prev_record_hash VARCHAR(64)
);

CREATE INDEX IF NOT EXISTS idx_audit_records_occurred_at ON audit.audit_records(occurred_at DESC);
CREATE INDEX IF NOT EXISTS idx_audit_records_actor_id ON audit.audit_records(actor_id);
CREATE INDEX IF NOT EXISTS idx_audit_records_event_type ON audit.audit_records(event_type);
CREATE INDEX IF NOT EXISTS idx_audit_records_resource_type ON audit.audit_records(resource_type);
CREATE INDEX IF NOT EXISTS idx_audit_records_incident_id ON audit.audit_records(incident_id);
CREATE UNIQUE INDEX IF NOT EXISTS idx_audit_records_hash ON audit.audit_records(record_hash);
