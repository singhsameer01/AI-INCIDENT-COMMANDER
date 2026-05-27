-- ============================================================
-- V1__create_incidents_schema.sql
-- Creates the incident_management schema and all supporting tables.
-- ============================================================

CREATE SCHEMA IF NOT EXISTS incident_management;

SET search_path TO incident_management, public;

-- ---------------------------------------------------------------
-- incidents
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS incident_management.incidents (
    id                       UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    title                    VARCHAR(500) NOT NULL,
    description              TEXT,
    severity                 VARCHAR(2)   NOT NULL CHECK (severity IN ('P0', 'P1', 'P2', 'P3')),
    status                   VARCHAR(20)  NOT NULL DEFAULT 'OPEN',
    detected_at              TIMESTAMPTZ  NOT NULL,
    acknowledged_at          TIMESTAMPTZ,
    resolved_at              TIMESTAMPTZ,
    closed_at                TIMESTAMPTZ,
    primary_service          VARCHAR(255) NOT NULL,
    affected_services        TEXT[]       NOT NULL DEFAULT '{}',
    detection_rule           VARCHAR(255),
    deployment_correlation_id UUID,
    assigned_to              VARCHAR(255),
    tags                     JSONB        DEFAULT '{}',
    created_at               TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at               TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_incidents_status
    ON incident_management.incidents (status);

CREATE INDEX idx_incidents_severity
    ON incident_management.incidents (severity);

CREATE INDEX idx_incidents_detected_at
    ON incident_management.incidents (detected_at DESC);

CREATE INDEX idx_incidents_primary_service
    ON incident_management.incidents (primary_service);

CREATE INDEX idx_incidents_tags
    ON incident_management.incidents USING GIN (tags);

-- ---------------------------------------------------------------
-- incident_evidence
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS incident_management.incident_evidence (
    id                UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    incident_id       UUID        NOT NULL REFERENCES incident_management.incidents (id),
    evidence_type     VARCHAR(50) NOT NULL,
    source_system     VARCHAR(100) NOT NULL,
    collected_at      TIMESTAMPTZ  NOT NULL,
    time_window_start TIMESTAMPTZ  NOT NULL,
    time_window_end   TIMESTAMPTZ  NOT NULL,
    data              JSONB        NOT NULL,
    summary           TEXT,
    relevance_score   FLOAT        CHECK (relevance_score BETWEEN 0 AND 1),
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_evidence_incident_id
    ON incident_management.incident_evidence (incident_id);

CREATE INDEX idx_evidence_type
    ON incident_management.incident_evidence (evidence_type);

CREATE INDEX idx_evidence_data
    ON incident_management.incident_evidence USING GIN (data);

-- ---------------------------------------------------------------
-- telemetry_snapshots
-- ---------------------------------------------------------------
CREATE TABLE IF NOT EXISTS incident_management.telemetry_snapshots (
    id            UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    incident_id   UUID         NOT NULL REFERENCES incident_management.incidents (id),
    snapshot_type VARCHAR(50)  NOT NULL,
    service_name  VARCHAR(255),
    window_start  TIMESTAMPTZ  NOT NULL,
    window_end    TIMESTAMPTZ  NOT NULL,
    data          JSONB        NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_snapshot_incident_id
    ON incident_management.telemetry_snapshots (incident_id);

CREATE INDEX idx_snapshot_type
    ON incident_management.telemetry_snapshots (snapshot_type);

CREATE INDEX idx_snapshot_service
    ON incident_management.telemetry_snapshots (service_name);
