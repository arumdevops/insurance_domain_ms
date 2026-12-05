# Current State Assessment (`insurance_domain_ms` vs. `Final_year_project` Plan)

**Assessment Date:** 2026-12-05  
**Base Repository:** `c:\Users\Arumugam\insurance_domain_ms`  
**Planning Folder:** `c:\Users\Arumugam\Final_year_project`

> **Key Finding:** The active repository (`insurance_domain_ms`) is **ahead** of the Dec 4 snapshot in `Final_year_project/DAILY_EXECUTION_LOG.md`. The API Gateway, cross-service validation, Resilience4j circuit breakers, Correlation IDs, OpenTelemetry/Jaeger, and Prometheus/Grafana are already built.

---

## 1. Component-by-Component Inventory

| Component | Port | Current State | Evidence in Codebase | Remaining Gap / Fix Needed |
|---|---|---|---|---|
| **API Gateway** | `8090` | **Built** | `services/api-gateway`: routes `/api/customers`, `/api/quotes`, `/api/policies`, `/api/rules`, `/api/claims`, `/api/audit`; `CorrelationIdGatewayFilter` injects/returns `X-Correlation-ID`. | Add JWT auth filter (Phase 6) and rate limiting if needed. |
| **Customer Service** | `8081` | **Built** | CRUD for `Customer`, `Driver`, `Vehicle` in PostgreSQL (`customerservice`); publishes `customer.events` to Kafka. | Add `@RestControllerAdvice` exception handler (duplicate email currently returns HTTP `500` instead of `409`). |
| **Policy Service** | `8080` | **Built** | `Quote` state machine + `Policy`, effective-dated `PolicyVersion`, `Endorsement`; `CustomerClient` uses `RestClient` + Resilience4j `Retry` & `CircuitBreaker`. | `QuoteService` does not yet call `rating-service` automatically; `CustomerClient` could also support driver/vehicle checks if desired. |
| **Rating Service** | `8082` | **Built (POC)** | `Rule`, `RuleVersion`, `RuleExecution` in PostgreSQL (`ratingservice`); `/api/v1/rules/evaluate/quote` works. | `spring-boot-starter-data-redis` is configured in `pom.xml`/`application.yml`, but **no caching code uses Redis yet**; rule evaluator is single-operator string split. |
| **Claims Service** | `8083` | **Built** | FNOL `Claim` creation/read; `PolicyClient` validates ownership & status via `policy-service` with Resilience4j `Retry` & `CircuitBreaker`; emits `claim.events`. | `NOT_CLAIMABLE` excludes `CANCELLED`, `EXPIRED`, `SUSPENDED` (so `BOUND` policies can also file claims—tighten to `ACTIVE`-only if strict business rule is desired). |
| **Risk / Fraud Service** | `8000` | **Built (POC)** | Python FastAPI consuming `claim.events`, computing hash-based risk score in memory, producing `risk.events`, exposing `/metrics` & `/health`. | Uses deterministic `hash(claim_id)` in-memory dict (acceptable if focus is AIOps; optionally add fault hooks or SQLite/Postgres persistence). |
| **Audit Service** | `8084` | **Blocked** | Placed under Docker Compose `profiles: ["audit"]`. `AuditEventConsumer` directly imports event classes from `customer-service`/`policy-service`, and `AuditEventService` references missing `ProcessedEventDto`/`ProcessedEventMapper`. | **Must fix or decouple** (use local JSON tree parsing + add missing DTO/mapper) so audit trails work cleanly. |
| **Observability (Metrics & Traces)** | `9090`, `3000`, `16686` | **Built** | OTel Java Agent in all JVM Dockerfiles → **Jaeger** (`16686`); **Prometheus** (`9090`) scraping JVM Actuator, FastAPI, Kafka/Postgres/Redis exporters; `alerts.yml` (8 rules); **Grafana** (`3000`). | **Docs drift:** `ARCHITECTURE_VISION.md` mentions **Tempo**, while Compose runs **Jaeger** (standardize docs on Jaeger). |
| **Log Aggregation (Loki)** | `3100` | **Missing** | Services currently log plain text to container stdout (`%5p [%X{correlationId:-}]`). | Add **JSON structured logging** + **Loki + Promtail/Alloy** so RCA agents can query logs via LogQL API. |
| **Security (JWT / Secrets)** | — | **Missing** | No Spring Security, Keycloak, or Vault in codebase. | Add lightweight Spring JWT / API key auth + Docker Secrets (locally) / AWS SSM (cloud) to fit 16GB RAM & ₹0–₹1k budget. |
| **SentinelOps AI Layer** | — | **Not Started (0%)** | Planned in `Final_year_project`: LangGraph, ChromaDB, `BAAI/bge-small-en-v1.5`, Groq LLM, Guardrails. | Core MTech implementation (Stages 3–6 of the execution plan). |

---

## 2. Existing Automated Tests in Repo

- **Unit / Integration Java Tests**:
  - `services/customer-service/src/test/...` (`CustomerServiceTest`, `CustomerControllerIntegrationTest` with Testcontainers)
  - `services/rating-service/src/test/...` (`RuleEngineServiceTest`)
- **End-to-End Bash Scripts (`testscript/`)**:
  - `smoke-test.sh` — Customer, driver, vehicle CRUD + rating rules evaluation
  - `policy-test.sh` — Quote → bind → activate → endorse → version `as-of` → cancel
  - `claims-test.sh` — FNOL claims + cross-service policy validation (`422` checks)
  - `gateway-test.sh` — Gateway routing + `X-Correlation-ID` across logs & Kafka
  - `resilience-test.sh` — Stops `customer-service`, verifies fast-fail `503`, circuit breaker `open` metric, and auto-recovery
  - `observability-test.sh` — Verifies Prometheus targets, Grafana, Jaeger, and `http_server_requests` metrics

---

## 3. Summary Readiness Score

- **Insurance Domain Microservices:** ~85% (only `audit-service` repair + minor error-handling/Redis polish left)
- **Observability & Resilience Foundation:** ~75% (Metrics + Traces + Correlation IDs + Circuit Breakers done; **Loki + JSON logs** missing)
- **Agentic AIOps (SentinelOps AI):** 0% (Ready to build once Stage 0–2 stabilization finishes)
- **Guardrails, Chaos Evaluation & AWS Deployment:** 0%
