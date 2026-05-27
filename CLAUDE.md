# AI Incident Commander — Developer Guide

## Project Overview

AI-powered incident investigation and remediation platform for distributed microservices. Detects incidents from telemetry, runs AI root-cause analysis via Spring AI (OpenAI gpt-4o primary, Anthropic claude-sonnet-4-6 fallback), and executes Kubernetes remediations with approval workflows.

## Repository Structure

```
ai-incident-commander/
├── pom.xml                          # Parent POM — Spring Boot 3.4.1, Java 21
├── docker-compose.yml               # Full local infrastructure stack
├── incident-commander-common/       # Shared DTOs, events, enums, Kafka constants
├── api-gateway/                     # Port 8080 — Spring Cloud Gateway + JWT + rate limiting
├── auth-service/                    # Port 8087 — OAuth2 Authorization Server + Keycloak
├── telemetry-ingestion-service/     # Port 8081 — Ingest logs/metrics/traces/K8s events
├── incident-analysis-service/       # Port 8082 — Detection rules + incident lifecycle
├── ai-orchestrator-service/         # Port 8084 — Spring AI analysis pipeline + RAG
├── remediation-service/             # Port 8083 — K8s executor + approval state machine
├── audit-service/                   # Port 8085 — Hash-chained tamper-evident audit log
├── notification-service/            # Port 8086 — Slack/PagerDuty/Email/Webhook
└── infra/
    ├── postgres/init.sql            # DB init: pgvector, uuid-ossp extensions
    ├── prometheus/prometheus.yml    # Scrapes all 8 services + exporters
    ├── tempo/tempo.yaml             # Grafana Tempo distributed tracing
    ├── otel/otel-collector.yaml     # OpenTelemetry Collector pipeline
    ├── grafana/dashboards/          # 5 pre-built Grafana dashboards
    ├── kubernetes/                  # Raw K8s manifests (7 files × 8 services + namespace)
    └── helm/incident-commander/     # Helm chart with dev/staging/prod values
```

## Architecture

**Hexagonal Architecture (Ports and Adapters)** strictly enforced per module:
- `domain/` — Pure Java. Zero Spring annotations. Mutable via domain methods only.
- `application/port/in/` — Inbound use case interfaces
- `application/port/out/` — Outbound adapter interfaces
- `application/service/` — Spring `@Service` implementing inbound ports
- `infrastructure/` — All Spring beans: JPA, Kafka, Redis, REST, AI adapters
- `presentation/rest/` — REST controllers + DTOs

**Rules (enforced by ArchUnit in incident-analysis-service):**
- No `@Autowired` field injection — constructor injection only
- Domain layer has zero Spring dependencies
- DTOs are Java records (immutable)

## Technology Stack

| Concern | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 3.4.1 + Spring WebFlux (reactive) |
| Messaging | Apache Kafka 7.7.0 (Confluent) — 14 topics + 14 DLQs |
| Databases | PostgreSQL 16 + pgvector (embeddings), Redis 7.2 |
| AI | Spring AI 1.0.0 — OpenAI gpt-4o + Anthropic claude-sonnet-4-6 |
| RAG | pgvector HNSW (1536-dim, cosine ops) via Spring AI VectorStore |
| Auth | Spring Authorization Server + Keycloak 26.0, RS256 JWT |
| Observability | Prometheus + Grafana + Loki + Tempo + OpenTelemetry |
| Logging | logstash-logback-encoder 8.0 — structured JSON (Loki-compatible) |
| Resilience | Resilience4j circuit breakers + retry + bulkhead |
| Build | Maven multi-module |
| Containerization | Docker + Kubernetes + Helm |
| CI/CD | GitHub Actions (`.github/workflows/ci.yml`) |

## Quick Start

### 1. Start infrastructure
```bash
cd ai-incident-commander
docker-compose up -d
```

Wait for all healthchecks to pass (postgres, redis, kafka, keycloak ~60s).

### 2. Build all modules
```bash
mvn clean compile
```

### 3. Run a service (example)
```bash
cd incident-analysis-service
mvn spring-boot:run
```

### 4. Build everything including tests
```bash
mvn clean verify
```

### 5. Build Docker images
```bash
for svc in api-gateway auth-service telemetry-ingestion-service incident-analysis-service ai-orchestrator-service remediation-service audit-service notification-service; do
  docker build -f $svc/Dockerfile -t incident-commander/$svc:latest .
done
```

## Service Ports

| Service | Port | Swagger UI |
|---|---|---|
| api-gateway | 8080 | — |
| telemetry-ingestion-service | 8081 | http://localhost:8081/swagger-ui.html |
| incident-analysis-service | 8082 | http://localhost:8082/swagger-ui.html |
| remediation-service | 8083 | http://localhost:8083/swagger-ui.html |
| ai-orchestrator-service | 8084 | http://localhost:8084/swagger-ui.html |
| audit-service | 8085 | http://localhost:8085/swagger-ui.html |
| notification-service | 8086 | — |
| auth-service | 8087 | — |

## Infrastructure Endpoints

| Service | URL | Credentials |
|---|---|---|
| Keycloak Admin | http://localhost:8090 | admin/admin |
| Grafana | http://localhost:3000 | admin/admin |
| Prometheus | http://localhost:9090 | — |
| Kafka (external) | localhost:9092 | — |
| Schema Registry | http://localhost:8085 | — |
| PostgreSQL | localhost:5432 | ic_user/ic_password |
| Redis | localhost:6379 | — |

## Environment Variables

| Variable | Default | Description |
|---|---|---|
| `OPENAI_API_KEY` | `sk-placeholder` | OpenAI API key (required for AI analysis) |
| `ANTHROPIC_API_KEY` | `placeholder` | Anthropic API key (fallback model) |
| `POSTGRES_HOST` | `localhost` | PostgreSQL host |
| `POSTGRES_USER` | `ic_user` | PostgreSQL username |
| `POSTGRES_PASSWORD` | `ic_password` | PostgreSQL password |
| `REDIS_HOST` | `localhost` | Redis host |
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | Kafka bootstrap |
| `SLACK_WEBHOOK_URL` | `` | Slack notification webhook |
| `PAGERDUTY_ROUTING_KEY` | `` | PagerDuty integration key |
| `SPRING_PROFILES_ACTIVE` | `dev` | Set to `prod` for JSON logging + production config |

## Kafka Topics

All 14 topics are auto-created by `KafkaTopicsConfig` in `incident-analysis-service` on first startup:

| Topic | Partitions | Producer | Consumer(s) |
|---|---|---|---|
| `logs.raw` | 6 | telemetry-ingestion | incident-analysis |
| `metrics.raw` | 6 | telemetry-ingestion | incident-analysis |
| `traces.raw` | 6 | telemetry-ingestion | incident-analysis |
| `deployments.events` | 3 | telemetry-ingestion | incident-analysis |
| `kubernetes.events` | 3 | telemetry-ingestion | incident-analysis |
| `incidents.detected` | 3 | incident-analysis | ai-orchestrator |
| `incidents.enriched` | 3 | ai-orchestrator | incident-analysis |
| `ai.analysis.request` | 3 | incident-analysis | ai-orchestrator |
| `ai.analysis.response` | 3 | ai-orchestrator | incident-analysis |
| `remediation.request` | 3 | ai-orchestrator | remediation-service |
| `remediation.executed` | 3 | remediation-service | audit, notification |
| `audit.events` | 3 | all services | audit-service |
| `notifications.events` | 3 | all services | notification-service |
| `approvals.pending` | 3 | remediation-service | remediation-service |

Each topic has a corresponding `.DLQ` topic for failed message routing.

## Database Schemas

Each service owns its schema in the shared `incident_commander` database:

| Service | Schema |
|---|---|
| incident-analysis-service | `incident_management` |
| ai-orchestrator-service | `ai_orchestrator` |
| remediation-service | `remediation` |
| audit-service | `audit` |
| auth-service | `auth` |

Flyway migrations run automatically on startup. Migration files are at `src/main/resources/db/migration/`.

## Incident Detection Rules

The `incident-analysis-service` runs 8 rules against incoming telemetry:

| Rule | Severity | Condition |
|---|---|---|
| ErrorSpikeRule | P1 | Error rate > 5% over 2-minute window |
| LatencyAnomalyRule | P1 | p99 latency > 2x baseline over 5 minutes |
| KafkaConsumerLagRule | P2 | Consumer lag > 100,000 for 3+ minutes |
| PodCrashLoopRule | P1 | Restart count > 3 in 10 minutes |
| DBConnectionSaturationRule | P0 | Connection pool usage > 90% for 2 minutes |
| DLQGrowthRule | P2 | DLQ size delta > 1,000 in 5 minutes |
| DeploymentErrorCorrelationRule | P1 | Error spike within 5 min of deployment |
| CascadingFailureRule | P0 | 3+ services with elevated error rates simultaneously |

## AI Analysis Pipeline

The `ai-orchestrator-service` runs a 6-step reactive pipeline per incident:

1. **TelemetryContextGathering** — Parallel: logs + metrics + traces (5s timeout)
2. **DeploymentCorrelation** — Parallel: deployments + K8s events (2s timeout)
3. **RAGKnowledgeRetrieval** — pgvector semantic search, top_k=5 (3s timeout)
4. **ContextDocumentConstruction** — Priority-weighted truncation, 32k token limit
5. **RootCauseAnalysis** — ChatClient call with 6-advisor chain (30s timeout)
6. **RemediationGeneration** — Ranked remediation suggestions

**Advisor chain** (ordered):
1. `PromptInjectionGuardAdvisor` — blocks injection patterns
2. `TokenCountingAdvisor` — Micrometer metrics
3. `ContextWindowManagementAdvisor` — trim if near model limits
4. `StructuredOutputAdvisor` — enforce JSON output
5. `RetryAdvisor` — max 3 retries, exponential backoff
6. `AuditLoggingAdvisor` — write to `audit.events` topic

## Remediation Categories

| Category | Approval Required | Examples |
|---|---|---|
| SAFE | No | RESTART_POD, CLEAR_CACHE, PAUSE_KAFKA_CONSUMER |
| RESTRICTED | 1 approver (SRE/ADMIN) | SCALE_DEPLOYMENT, REROUTE_TRAFFIC |
| DANGEROUS | 2 approvers | ROLLBACK_DEPLOYMENT, DB_FAILOVER, MASS_RESTART |

## RBAC Roles

| Role | Permissions |
|---|---|
| ROLE_VIEWER | Read incidents, audit records |
| ROLE_DEVELOPER | Read incidents, trigger AI analysis |
| ROLE_SRE | All DEVELOPER + acknowledge/resolve incidents, approve remediations |
| ROLE_ADMIN | All SRE + execute remediations, ingest knowledge documents |

## Production Logging

All services use [logstash-logback-encoder](https://github.com/logfellow/logstash-logback-encoder) for structured JSON output when `spring.profiles.active=prod`.

### Profiles

| Profile | Format | Level |
|---|---|---|
| `dev` (default) | Coloured human-readable — `traceId / spanId / correlationId` in pattern | DEBUG for `com.incidentcommander` |
| `prod` | JSON via `LogstashEncoder` — Loki-compatible, wrapped in `AsyncAppender(queueSize=2048)` | INFO for `com.incidentcommander`, WARN for everything else |

### MDC context fields (always populated in prod logs)

| Field | Source |
|---|---|
| `traceId` | Micrometer Tracing / OTel (auto-propagated via `Hooks.enableAutomaticContextPropagation()`) |
| `spanId` | Same as above |
| `correlationId` | `X-Correlation-ID` request header (auto-generated UUID if absent) |
| `userId` | `X-User-ID` request header (set by api-gateway from JWT sub claim) |
| `incidentId` | Set manually in service code via `MDC.put("incidentId", id)` |

### Request filters (all WebFlux services)

- `MdcContextFilter` (`@Order(-100)`) — extracts `correlationId` and `userId` from headers into Reactor context; echoes `X-Correlation-ID` on the response
- `AccessLogFilter` (`@Order(-99)`) — logs `method`, `path`, `status`, `durationMs` to the `ACCESS` logger after each request

### Run with prod logging locally

```bash
SPRING_PROFILES_ACTIVE=prod mvn spring-boot:run -pl incident-analysis-service
```

---

## Production Readiness

### Graceful shutdown
All services set `server.shutdown: graceful` with `spring.lifecycle.timeout-per-shutdown-phase: 30s`. On SIGTERM the server stops accepting new requests and waits up to 30 seconds for in-flight requests to drain.

### JVM flags (Docker / Kubernetes)
All Dockerfiles pass production JVM flags:

```
-XX:+UseZGC -XX:+ZGenerational
-XX:MaxRAMPercentage=75.0 -XX:InitialRAMPercentage=50.0
-XX:+ExitOnOutOfMemoryError
-XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/tmp/heapdump.hprof
-Djava.security.egd=file:/dev/./urandom
-Dspring.profiles.active=prod
```

ZGC is used because it keeps pause times <1ms regardless of heap size — important for low-latency incident detection.

### HikariCP tuning

| Service | Pool name | max-pool-size | leak-detection-threshold |
|---|---|---|---|
| ai-orchestrator-service | AiOrchestratorPool | 20 | 60s |
| remediation-service | RemediationPool | 15 | — |
| audit-service | AuditPool | 10 | — |
| auth-service | AuthPool | 10 | — |
| incident-analysis-service | (pre-configured) | 15 | 60s |

### Security headers (api-gateway)
The gateway injects the following response headers on all proxied responses:

| Header | Value |
|---|---|
| `X-Frame-Options` | `DENY` |
| `Strict-Transport-Security` | `max-age=31536000; includeSubDomains; preload` |
| `Content-Security-Policy` | `default-src 'self'; frame-ancestors 'none'` |
| `Referrer-Policy` | `STRICT_ORIGIN_WHEN_CROSS_ORIGIN` |
| `X-Content-Type-Options` | `nosniff` |

### Resilience4j (ai-orchestrator-service)
Six named circuit breakers protect all external I/O calls:

| Instance | Protects |
|---|---|
| `LogsCircuitBreaker` | Loki / Elasticsearch log queries |
| `MetricsCircuitBreaker` | Prometheus metrics queries |
| `TracesCircuitBreaker` | Tempo / Jaeger trace queries |
| `KafkaHealthCircuitBreaker` | Kafka consumer lag checks |
| `K8sEventsCircuitBreaker` | Kubernetes API event queries |
| `RemediationCircuitBreaker` | Remediation execution calls |

Default config: `slidingWindowSize=10`, `failureRateThreshold=50%`, `waitDurationInOpenState=30s`. Retry: 3 attempts, 1s base, exponential ×2. Bulkhead: max 5 concurrent AI analysis calls.

### WebClient timeouts (ai-orchestrator-service)
All external `WebClient` instances share a Netty `HttpClient` configured with:
- Connect timeout: 5 000 ms
- Response timeout: 10 s (read + write handlers registered via `doOnConnected`)

---

## Testing

```bash
# Unit tests only
mvn test

# Integration tests (requires Docker)
mvn verify -pl incident-analysis-service

# Specific module
mvn test -pl incident-commander-common
mvn test -pl incident-analysis-service

# Architecture tests (ArchUnit)
mvn test -pl incident-analysis-service -Dtest=ArchitectureTest
```

## Adding a New Service

1. Create the module directory and `pom.xml` extending the parent
2. Add the module to `pom.xml` `<modules>` list
3. Follow hexagonal package structure: `domain/`, `application/`, `infrastructure/`, `presentation/`
4. Add `@SpringBootApplication` entry point
5. Add `application.yml` with `server.port`, `management.*` (actuator), datasource if needed
6. Add `logback-spring.xml` (copy from `api-gateway`)
7. Add `Dockerfile` (copy from any existing service, update artifact name)
8. Add K8s manifests under `infra/kubernetes/{service-name}/`
9. Add Helm values entry under `services:` in `infra/helm/incident-commander/values.yaml`
10. Add Prometheus scrape config in `infra/prometheus/prometheus.yml`

## Common Issues

### Kafka topics not found on startup
Topics are created by `incident-analysis-service`. Start that service first, or start all services simultaneously — Spring's `NewTopic` beans use `KafkaAdmin` which creates topics on context refresh.

### AI analysis returns stub responses
Set `OPENAI_API_KEY` environment variable to a valid OpenAI API key. Without it, the service starts but AI calls fail and return placeholder responses.

### pgvector extension missing
Run `docker-compose up postgres` and verify the init script ran: `docker exec ic-postgres psql -U ic_user -d incident_commander -c "\dx"` — should show `vector` extension.

### Keycloak realm not configured
After `docker-compose up keycloak`, create a realm `incident-commander` and a client `incident-commander-backend` with client credentials grant at http://localhost:8090.

### traceId / spanId blank in logs
Ensure `Hooks.enableAutomaticContextPropagation()` is called in the `static {}` block of the `@SpringBootApplication` class **before** the Spring context starts. Without this, Micrometer Tracing cannot propagate trace context to SLF4J MDC across reactive operator boundaries.

### Logs not appearing as JSON in prod
Set `SPRING_PROFILES_ACTIVE=prod`. The `!prod` profile uses a coloured pattern encoder; the `prod` profile activates `LogstashEncoder`. Also confirm `net.logstash.logback:logstash-logback-encoder` is on the classpath (check service `pom.xml`).

## Adding a New Service — Production Checklist

When creating a new service beyond what is listed in the repo:

11. Add `net.logstash.logback:logstash-logback-encoder` (no version) to the service `pom.xml`
12. Copy `logback-spring.xml` from `api-gateway` and update `<springProperty name="appName" .../>`
13. Add `static { Hooks.enableAutomaticContextPropagation(); }` to the `@SpringBootApplication` class
14. Copy `MdcContextFilter.java` and `AccessLogFilter.java` from any existing WebFlux service
15. Add `server.shutdown: graceful` and `spring.lifecycle.timeout-per-shutdown-phase: 30s` to `application.yml`
16. Update the Dockerfile `ENTRYPOINT` with the standard JVM flags (copy from any existing Dockerfile)
17. If the service has a datasource, add a `hikari:` block to `application.yml` and use `${POSTGRES_USER:ic_user}` / `${POSTGRES_PASSWORD:ic_password}`

## Code Conventions

- **No `@Autowired` field injection** — constructor injection only (ArchUnit enforces this)
- **DTOs are Java records** — use records for all API-facing data transfer objects
- **Domain models have no Spring annotations** — domain service beans are registered via `@Bean` in a `DomainServiceConfig` or `DomainConfig` class
- **Error responses use RFC 7807** — use `ErrorResponseDto` from `incident-commander-common`
- **All reactive code** — never block on the event loop; use `Schedulers.boundedElastic()` for I/O-bound blocking calls
- **MDC in reactive code** — never call `MDC.put()` directly on a reactive chain; use `contextWrite` in a `WebFilter` and let `Hooks.enableAutomaticContextPropagation()` bridge to MDC
- **MapStruct `@Named` qualifiers in interfaces** — helper methods referenced via `qualifiedByName` must be `default`, not `static` (MapStruct cannot generate implementations for `static` interface methods)
- **No comments explaining what** — only comment the non-obvious why
