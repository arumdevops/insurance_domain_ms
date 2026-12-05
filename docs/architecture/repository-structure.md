# Repository Structure

Actual structure of `c:\Users\Arumugam\insurance_domain_ms` aligned with the **SentinelOps AI + PolicyFlow** MTech scope.

```text
insurance_domain_ms/
├── AGENTS.md                        # AI assistant bootstrap entrypoint
├── INSTRUCTION.md                   # Locked tech stack, constraints & guardrails
├── STATE.md                         # Active stage, blockers & exact next command
├── README.md                        # End-to-end 2-loop flow & 12-week plan
├── docker-compose.yml               # Local stack (services, Kafka, Postgres, Redis, OTel/Jaeger, Prom, Grafana)
├── docker/
│   └── postgres-init/
│       └── init.sql                 # Creates per-service PostgreSQL DBs
├── observability/
│   ├── prometheus/
│   │   ├── prometheus.yml           # Scrape targets (Java services, gateway, risk, exporters)
│   │   └── alerts.yml               # 8 alert rules (ServiceDown, High5xxRate, CircuitBreakerOpen, etc.)
│   └── grafana/
│       ├── provisioning/            # Datasources & dashboard provisioning
│       └── dashboards/
│           └── policyflow-overview.json
├── services/
│   ├── api-gateway/                 # Spring Cloud Gateway (:8090) + CorrelationIdGatewayFilter
│   ├── customer-service/            # Spring Boot (:8081): Customer, Driver, Vehicle + Kafka producer/consumer
│   ├── policy-service/              # Spring Boot (:8080): Quote, Policy, PolicyVersion, Endorsement + CustomerClient
│   ├── rating-service/              # Spring Boot (:8082): Rule, RuleVersion, RuleExecution (+ Redis config)
│   ├── claims-service/              # Spring Boot (:8083): Claim FNOL + PolicyClient + Kafka producer
│   ├── audit-service/               # Spring Boot (:8084): Kafka AuditEvent consumer [Stage 1 fix pending]
│   ├── risk-service/                # Python FastAPI (:8000): claim.events -> risk.events POC + /metrics
│   └── sentinelops-ai/              # [Target: Stages 3–5] Python FastAPI + LangGraph + ChromaDB + Groq + Guardrails
├── testscript/
│   ├── smoke-test.sh                # Customer + Rating end-to-end checks
│   ├── policy-test.sh               # Quote -> Bind -> Activate -> Endorse -> As-Of -> Cancel
│   ├── claims-test.sh               # FNOL + PolicyClient cross-service validation
│   ├── gateway-test.sh              # Gateway routing + X-Correlation-ID across logs & Kafka
│   ├── resilience-test.sh           # Stops customer-service, checks 503 + CircuitBreaker open + recovery
│   └── observability-test.sh        # Verifies Prometheus targets, Grafana, Jaeger
└── docs/
    ├── summary.md                   # Concise project summary
    ├── adr/                         # Architecture Decision Records (001–008)
    ├── api/                         # REST API specification overview
    ├── architecture/                # Mermaid diagrams, roadmap & repository structure
    ├── database/                    # SQL schemas & service data ownership
    └── mtech-proposal/              # Examiner guide, current state assessment, Stage 0–8 plan & tests
```

## Java Service Internal Layout

Every Spring Boot microservice under `services/*` uses a three-layer package layout:

1. **`domain/`** — JPA entities (`model/`), Spring Data repositories (`repository/`), and Kafka domain events (`event/`).
2. **`application/`** — Transactional service classes (`service/`), DTOs (`dto/`), and MapStruct mappers (`mapper/`).
3. **`infrastructure/`** — REST controllers (`web/controller/`), `CorrelationIdFilter` (`web/`), Resilience4j HTTP clients (`client/`), and Kafka producers/consumers (`kafka/`).
4. **`resources/`** — `application.yml` (with `server.servlet.context-path: /api` and Actuator/Prometheus config).

## Python Services

- **`services/risk-service/`**: FastAPI (`src/main/python/app/main.py`) with `confluent-kafka` and `prometheus-fastapi-instrumentator`.
- **`services/sentinelops-ai/`** *(Stages 3–5)*: FastAPI + LangGraph state machine, ChromaDB (`BAAI/bge-small-en-v1.5`), pluggable LLM provider (**Groq** baseline, **Gemini** eval in Stage 7), telemetry tools (Prometheus/Loki/Jaeger), and PII/citation/HITL guardrails.
