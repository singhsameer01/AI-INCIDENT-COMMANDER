package com.incidentcommander.ai.infrastructure.ai.config;

import org.springframework.context.annotation.Configuration;

/**
 * Vector store configuration.
 *
 * <p>The {@code PgVectorStore} bean is fully auto-configured by
 * {@code spring-ai-pgvector-store-spring-boot-starter} using the following
 * {@code application.yml} properties:</p>
 *
 * <pre>
 * spring:
 *   ai:
 *     vectorstore:
 *       pgvector:
 *         index-type: HNSW
 *         distance-type: COSINE_DISTANCE
 *         dimensions: 1536
 *         initialize-schema: true
 * </pre>
 *
 * <p>With {@code initialize-schema: true} Spring AI will automatically create
 * the {@code vector_store} table and the required {@code pgvector} extension
 * on first startup. No manual DDL is needed.</p>
 *
 * <p>Inject {@code VectorStore} directly where needed — Spring will supply the
 * auto-configured {@code PgVectorStore} implementation.</p>
 */
@Configuration
public class VectorStoreConfig {
    // Intentionally empty: PgVectorStore is auto-configured by the Spring AI starter.
}
