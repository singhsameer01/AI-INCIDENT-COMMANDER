CREATE SCHEMA IF NOT EXISTS ai_orchestrator;

CREATE TABLE IF NOT EXISTS ai_orchestrator.ai_analyses (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    incident_id VARCHAR(255) NOT NULL,
    analysis_type VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    root_cause_summary TEXT,
    confidence_score DOUBLE PRECISION,
    input_tokens INTEGER DEFAULT 0,
    output_tokens INTEGER DEFAULT 0,
    latency_ms BIGINT DEFAULT 0,
    model_provider VARCHAR(100),
    model_name VARCHAR(100),
    rag_documents_used TEXT,
    error_message TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT NOW(),
    completed_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX IF NOT EXISTS idx_ai_analyses_incident_id ON ai_orchestrator.ai_analyses(incident_id);
CREATE INDEX IF NOT EXISTS idx_ai_analyses_status ON ai_orchestrator.ai_analyses(status);
CREATE INDEX IF NOT EXISTS idx_ai_analyses_created_at ON ai_orchestrator.ai_analyses(created_at DESC);

CREATE TABLE IF NOT EXISTS ai_orchestrator.knowledge_documents (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title VARCHAR(500) NOT NULL,
    document_type VARCHAR(50) NOT NULL,
    source VARCHAR(500),
    content TEXT NOT NULL,
    tags TEXT,
    service_names TEXT,
    indexed_at TIMESTAMP WITH TIME ZONE DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_knowledge_documents_type ON ai_orchestrator.knowledge_documents(document_type);
CREATE INDEX IF NOT EXISTS idx_knowledge_documents_indexed_at ON ai_orchestrator.knowledge_documents(indexed_at DESC);
