# Project State Tracker (`STATE.md`)

**Last Updated:** 2026-12-05  
**Active Stage:** `Stage 0` (Baseline Validation & 16 GB RAM Fit)  
**Primary LLM Target:** Groq (`langchain-groq`) — Gemini comparison reserved for `Stage 7`

---

## Stage Progress Checklist

- [ ] **Stage 0:** Baseline validation (`docker compose up -d --build`, `-Xmx384m` JVM caps, all 6 `testscript/*.sh` pass)
- [ ] **Stage 1:** Platform stabilization (fix `audit-service`, duplicate-email `409` handler, Redis `@Cacheable` in `rating-service`)
- [ ] **Stage 2:** Complete observability (JSON logs + Loki/Promtail + Alertmanager webhook + tuned alert windows)
- [ ] **Stage 3:** Knowledge base & RAG (`services/sentinelops-ai` + ChromaDB + `BAAI/bge-small-en-v1.5`, `Recall@3 ≥ 80%`)
- [ ] **Stage 4:** SentinelOps AI core (LangGraph 5-agent workflow + Groq + Jaeger/Loki/Prom tools, diagnose outage ≤15s)
- [ ] **Stage 5:** Guardrails & security (PII redactor, injection delimiters, citation verifier, HITL gate, gateway JWT)
- [ ] **Stage 6:** Load & chaos suite (`k6` traffic + 8 fault-injection scenarios, Top-1 RCA ≥ 87.5%)
- [ ] **Stage 7:** Multi-model & ablation evaluation (Log-only vs. Single-RAG vs. Groq Multi-Agent vs. Gemini Flash/Flash-Lite)
- [ ] **Stage 8:** Lean single-EC2 AWS deploy + CI + thesis defense package

---

## What Is Already Working (Verified)

- `services/api-gateway` (`8090`): routes `/api/*` → `/api/api/v1/*`, injects/returns `X-Correlation-ID`
- `services/customer-service` (`8081`): Customer/Driver/Vehicle CRUD + Kafka `customer.events`
- `services/policy-service` (`8080`): Quote lifecycle, Policy, effective-dated `PolicyVersion`, Endorsements, `CustomerClient` (Resilience4j) + Kafka `policy.events`
- `services/rating-service` (`8082`): Rule CRUD & evaluation + PostgreSQL (`Redis` dependency present, caching not yet wired)
- `services/claims-service` (`8083`): FNOL claims + `PolicyClient` (Resilience4j) + Kafka `claim.events`
- `services/risk-service` (`8000`): FastAPI Kafka consumer (`claim.events` → `risk.events`) + `/metrics`
- Observability in `docker-compose.yml`: OTel Java agent → **Jaeger** (`16686`), **Prometheus** (`9090`), **Grafana** (`3000`), `kafka-exporter` (`9308`), `postgres-exporter` (`9187`), `redis-exporter` (`9121`)
- Verification scripts in `testscript/`: `smoke-test.sh`, `policy-test.sh`, `claims-test.sh`, `gateway-test.sh`, `observability-test.sh`, `resilience-test.sh`

---

## Known Blockers & Technical Debt

1. **`audit-service` (`8084`) does not compile / is behind `profiles: ["audit"]`:**
   - `AuditEventConsumer.java` imports event classes from `customer-service` and `policy-service` packages.
   - `AuditEventService.java` imports missing `ProcessedEventDto` and `ProcessedEventMapper`.
   - **Planned fix:** Stage 1.
2. **No Log Aggregation (`Loki`) yet:**
   - Services log plain text to stdout. Need JSON logs + Promtail + Loki before Stage 4 RCA log queries.
   - **Planned fix:** Stage 2.
3. **Duplicate email in `customer-service` returns `500`:**
   - Add `@RestControllerAdvice` returning `409 Conflict` in Stage 1 (and update `testscript/smoke-test.sh` line 40).
4. **Redis unused in `rating-service`:**
   - Wire `@Cacheable` on active rules in Stage 1.

---

## Exact Next Step (Resume Here)

1. In `docker-compose.yml`, add `-Xms128m -Xmx384m` to `x-otel-java.JAVA_TOOL_OPTIONS` to fit 16 GB RAM cleanly.
2. Run `docker compose up -d --build`.
3. Execute all 6 scripts in `testscript/` (`smoke-test.sh`, `policy-test.sh`, `claims-test.sh`, `gateway-test.sh`, `observability-test.sh`, `resilience-test.sh`) and confirm `Failed: 0`.
4. Mark Stage 0 complete in this file and begin Stage 1 (`audit-service` repair).
