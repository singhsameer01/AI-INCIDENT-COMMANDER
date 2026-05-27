CREATE SCHEMA IF NOT EXISTS remediation;

CREATE TABLE IF NOT EXISTS remediation.remediation_actions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    incident_id VARCHAR(255) NOT NULL,
    action_type VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    target_resource VARCHAR(500),
    namespace VARCHAR(255),
    parameters TEXT,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    requested_by VARCHAR(255),
    reason TEXT,
    approval_request_id VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    executed_at TIMESTAMP WITH TIME ZONE,
    execution_log TEXT,
    rollback_available BOOLEAN DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS remediation.approval_requests (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    remediation_action_id VARCHAR(255) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    required_approvers TEXT,
    current_approvals TEXT,
    current_rejections TEXT,
    required_approval_count INTEGER DEFAULT 1,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    expires_at TIMESTAMP WITH TIME ZONE,
    rejection_reason TEXT
);

CREATE INDEX IF NOT EXISTS idx_remediation_actions_incident_id
    ON remediation.remediation_actions(incident_id);
CREATE INDEX IF NOT EXISTS idx_remediation_actions_status
    ON remediation.remediation_actions(status);
CREATE INDEX IF NOT EXISTS idx_approval_requests_remediation_id
    ON remediation.approval_requests(remediation_action_id);
CREATE INDEX IF NOT EXISTS idx_approval_requests_status
    ON remediation.approval_requests(status);
