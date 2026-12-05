# Project State Tracker (`STATE.md`)

**Last Updated:** 2026-12-05  
**Active Stage:** `Stage 1` (Stabilization)  
**Scope:** locked in [ADR-009](docs/adr/009-scope-lock-and-resource-budget.md). Do not add scope without updating that ADR and this file.  
**Primary LLM Target:** Groq (`langchain-groq`). Gemini is an optional stretch run in Stage 7.

---

## Environment Budget

- Docker Desktop is limited to **8 GB RAM and 4 CPUs** (WSL2 `.wslconfig`: memory=8GB, processors=4, swap=2GB; swap can hide memory pressure, so judge fit by RAM; laptop has more; do not raise the limit unless a measured requirement does not fit, and record the reason here).
- Measured idle baseline (2026-12-05, `docker stats --no-stream`): about **1.6 GiB** across 14 containers (Kafka and kafka-exporter were not running in that snapshot). JVM services idle at 235-275 MiB each. CPU, not RAM, is the tighter limit: JVMs sit at 65-85% of a core while starting.
- k6 runs on the host with at most 10 virtual users. `sentinelops-ai` may run on the host during development if Docker memory gets tight.

---

## Stage Progress Checklist

- [x] **Stage 0:** Baseline validation (`docker compose up -d --build`, compose memory caps, all 6 `testscript/*.sh` pass, Docker memory under 4 GiB idle)
- [ ] **Stage 1:** Stabilization (Redis `@Cacheable` in `rating-service`, structured error responses with `409` on duplicate email, Kafka `correlationId` and key checks, tests for new code)
- [ ] **Stage 2:** Observability (JSON logs, Loki + Promtail, Alertmanager to a stub webhook, fast alert timing)
- [ ] **Stage 3:** Load and first faults (`k6` traffic, 4 fault scripts, ground-truth file)
- [ ] **Stage 4:** Knowledge base and RAG (`sentinelops-ai` skeleton, ChromaDB, `BAAI/bge-small-en-v1.5`, `Recall@3 >= 80%`)
- [ ] **Stage 5:** Triage graph (deterministic collectors + 2 Groq LLM calls, incident store, diagnose outage in 15s or less)
- [ ] **Stage 6:** Guardrails and minimal auth (PII scrubber, injection delimiters, citation verifier, HITL gate, gateway API key)
- [ ] **Stage 7:** Remaining faults and evaluation (6 faults x 3 runs, log-only vs single-RAG vs full pipeline, Gemini optional)
- [ ] **Stage 8:** Lean single-EC2 AWS deploy, CI, thesis and demo package

---

## Stage 0 Result (2026-12-05)

- Test scripts, all with 0 failures: smoke 20, policy 13, claims 11, gateway 20, observability 7, resilience 4 (75 checks).
- 16 containers: none `OOMKilled`, restart count 0. Memory about 2.4 GiB just after the test run.
- Fixed: Kafka health check and `restart: on-failure` for Kafka and `kafka-exporter`.
- Test gap: `observability-test.sh` passes a job if any one target is up.

## What Is Already Working (Verified)

- `api-gateway` (`8090`): routes `/api/*` to `/api/api/v1/*`, injects and returns `X-Correlation-ID`
- `customer-service` (`8081`), `policy-service` (`8080`), `rating-service` (`8082`), `claims-service` (`8083`), `risk-service` (`8000`)
- Cross-service validation: `policy-service` checks the customer before quote creation, `claims-service` checks the policy (exists, same customer, claimable status) before claim creation. Both use `RestClient` with timeouts, Resilience4j retry and circuit breaker (`CustomerClient`, `PolicyClient`), return `422` for unknown references and `503` when the dependency is down.
- Observability: OpenTelemetry Java agent to **Jaeger** (`16686`), **Prometheus** (`9090`) with alert rules, **Grafana** (`3000`), exporters for Kafka, Postgres and Redis
- Scripts in `testscript/`: `smoke-test.sh`, `policy-test.sh`, `claims-test.sh`, `gateway-test.sh`, `observability-test.sh`, `resilience-test.sh`

---

## Parked / Cut

- **`audit-service`:** parked (not on the RCA path, costs RAM). Removed from compose, gateway routes and Prometheus targets. Source kept with `services/audit-service/PARKED.md`.
- **Gateway JWT:** replaced by a simple API key filter in Stage 6.
- **Kubernetes, Keycloak, Vault, new insurance features:** out of scope.

---

## Known Issues and Technical Debt

1. No log aggregation. Services log plain text. Fix in Stage 2.
2. Duplicate email in `customer-service` returns `500`. There is no `@RestControllerAdvice` in any service. Fix in Stage 1 (shared pattern: structured error body with `correlationId`).
3. Redis is configured but unused in `rating-service`. Fix in Stage 1.
4. `policy-service`, `claims-service` have no unit tests. Add tests for new code as each stage lands.
5. `risk-service` consumer does not carry `correlationId` into its own logs or events. Check in Stage 1.
6. Alert timing is too slow for the 30s gate: scrape and evaluation are 15s, `for:` values are 1-5 minutes, Alertmanager default `group_wait` is 30s. Fix in Stage 2.

---

## Exact Next Step (Resume Here)

1. Structured error responses with `correlationId` in each service; `409` on duplicate email.
2. Redis `@Cacheable` for rules in `rating-service`, cleared when a rule or version changes.
3. Check Kafka `correlationId` and message keys, including `risk-service`.
4. Add tests for the new code, then run all 6 scripts again.
