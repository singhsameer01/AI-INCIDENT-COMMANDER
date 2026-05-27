-- Initialize PostgreSQL for AI Incident Commander
CREATE SCHEMA IF NOT EXISTS incident_management;

CREATE EXTENSION IF NOT EXISTS pgvector;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS pg_stat_statements;
CREATE EXTENSION IF NOT EXISTS pg_trgm;

-- Set search path
SET search_path TO incident_management, public;
