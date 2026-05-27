# AI Incident Commander

AI-powered incident investigation and remediation platform for distributed microservices systems.

## Stack

- Java 21, Spring Boot 3.4.1, Spring AI 1.0.0
- Spring WebFlux (reactive), Spring Kafka, Spring Data JPA
- PostgreSQL 16 (with pgvector), Redis 7.2 Cluster, Kafka 3.x
- OpenTelemetry, Micrometer, Prometheus, Grafana, Loki, Tempo
- Kubernetes (Helm), Argo Rollouts (canary)

## Modules

| Module | Port | Responsibility |
|---|---|---|
| `incident-commander-common` | – | Shared DTOs, Kafka topic constants, security utilities |
| `api-gateway` | 8080 | Single entry point, routing, auth, rate limiting |
| `auth-service` | 8087 | JWT issuance, OAuth2, RBAC, Keycloak integration |
| `telemetry-ingestion-service` | 8081 | Logs / metrics / traces / deployment / k8s ingestion |
| `incident-analysis-service` | 8082 | Rule-based + AI-assisted incident detection |
| `ai-orchestrator-service` | 8084 | Spring AI reasoning pipeline, RAG, tool calling |
| `remediation-service` | 8083 | Remediation execution, approval workflow |
| `audit-service` | 8085 | Immutable audit trail (hash-chained) |
| `notification-service` | 8086 | Slack / PagerDuty / email / webhook |

## Architecture

Hexagonal (Ports & Adapters) per service, DDD-inspired bounded contexts:

```
src/main/java/com/incidentcommander/{service}/
  application/    # use cases, ports (in/out), application services
  domain/         # entities, value objects, domain services, events, exceptions
  infrastructure/ # persistence, messaging (Kafka), external adapters, security, config
  presentation/   # REST controllers, DTOs, exception handlers
```

## Local development

```bash
# Start infrastructure (postgres, kafka, redis, observability)
docker compose up -d

# Build all modules
./mvnw -T 1C clean install -DskipTests

# Run a single service
./mvnw -pl api-gateway spring-boot:run
```

## Build phases

Phased delivery per `ai-incident-commander-architecture.json`:

1. Foundation (parent POM, shared lib, api-gateway, auth-service, CI)
2. Telemetry ingestion + rule-based incident detection
3. AI orchestration + RAG + tool calling
4. Remediation engine + approval workflow + audit + notifications
5. Observability + resilience hardening
6. Kubernetes + Helm + production rollout

See `ai-incident-commander-architecture.json` (in repo root parent dir) for the full spec.
