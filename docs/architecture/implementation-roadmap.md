# Implementation Roadmap (12-Week MTech Plan)

This roadmap aligns `docs/architecture/` with the locked **SentinelOps AI + PolicyFlow** MTech scope. Detailed commands and mandatory exit gate criteria for each stage live in [03-EXACT-EXECUTION-PLAN-AND-TESTS.md](file:///c:/Users/Arumugam/insurance_domain_ms/docs/mtech-proposal/03-EXACT-EXECUTION-PLAN-AND-TESTS.md).

> **Scope Rule:** Insurance CRUD features are frozen. No Kubernetes/EKS, Helm, Terraform, Keycloak, HashiCorp Vault, or Next.js frontend will be built.

---

## Stage 0: Baseline Validation & 16 GB RAM Fit (Week 1)
- Verify existing containers via `docker compose up -d --build`.
- Add `-Xms128m -Xmx384m` heap caps in `docker-compose.yml` (`x-otel-java.JAVA_TOOL_OPTIONS`).
- **Gate:** All 6 scripts in `testscript/*.sh` pass (`Failed: 0`).

## Stage 1: Platform Stabilization (Weeks 1–2)
- Fix `audit-service` (parse Kafka JSON generically via `ObjectMapper` instead of importing other services' event classes; add missing `ProcessedEventDto`/`ProcessedEventMapper`; enable in default Compose).
- Add `@RestControllerAdvice` in `customer-service` (duplicate email → `409 Conflict`).
- Wire `@Cacheable` Redis caching for active rules in `rating-service`.
- **Gate:** `mvn test` passes across all Java services; audit events persist in PostgreSQL; Redis cache keys verified.

## Stage 2: Complete Observability Triad (Week 2)
- Enable JSON structured logging (`correlationId`, `traceId`, `spanId`) across all services.
- Add **Loki + Promtail** and **Alertmanager** webhook (`http://sentinelops-ai:8001/webhook/alert`) to `docker-compose.yml`; tune critical alert `for:` windows (`15s–30s`).
- **Gate:** Query Loki by `X-Correlation-ID` returns multi-service JSON logs; Alertmanager fires within `≤30s`.

## Stage 3: Knowledge Base & RAG Pipeline (Week 3)
- Scaffold `services/sentinelops-ai` (Python FastAPI + **ChromaDB** + `BAAI/bge-small-en-v1.5`).
- Index `docs/adr/*.md`, `docs/architecture/*`, `observability/prometheus/alerts.yml`, and SRE runbooks.
- **Gate:** `Recall@3 ≥ 80%` on 10 curated insurance incident queries.

## Stage 4: SentinelOps AI Core — LangGraph + Groq (Weeks 4–5)
- Implement `llm_provider.py` targeting **Groq** (`langchain-groq`) initially.
- Build PromQL, Loki LogQL, Jaeger Trace API, and Domain Topology tools.
- Build the 5-agent **LangGraph** workflow: `Observe → RAG → RCA → Business Impact → Runbook`.
- **Gate:** Stopping `customer-service` triggers automatic diagnosis identifying `customer-service` as root cause and blocked Quotes as business impact in `≤15s`.

## Stage 5: Enterprise Guardrails & Security (Weeks 6–7)
- Pre-LLM PII scrubber (`email`, `phone`, `dateOfBirth`, `licenseNumber`, `vin`, tokens).
- Prompt-injection isolation delimiters for untrusted log/payload strings.
- Evidence-citation verification gate + Human-in-the-Loop (HITL) approval queue for state-mutating actions.
- Lightweight JWT/API-key auth at `api-gateway` and `.env` / Docker Secrets.
- **Gate:** `0%` PII leakage; prompt injection ignored; unauthenticated gateway requests return `401`.

## Stage 6: Load & Chaos Fault-Injection Suite (Weeks 8–9)
- Build `k6` background insurance traffic script.
- Automate **8 repeatable fault scenarios** (service stop, network latency, DB pool exhaustion, downstream outage, bad rating rule, Kafka consumer stall, Redis outage, risk-service crash) using Docker/Toxiproxy.
- **Gate:** `100%` fault detection (`≤30s`), `≥87.5%` Top-1 RCA accuracy, `8/8` clean recovery.

## Stage 7: Multi-Model & Ablation Evaluation (Week 10)
- Replay captured incident telemetry bundles across **Log-only LLM**, **Single-Agent RAG**, **Groq Multi-Agent**, and **Google Gemini (Flash / Flash-Lite)**.
- Generate quantitative thesis tables/charts: Top-1 RCA Accuracy, MTTI, Token Cost/Incident, and Safety.
- **Gate:** Automated benchmark script reproduces final thesis metrics cleanly.

## Stage 8: Lean AWS Demo & Thesis Packaging (Weeks 11–12)
- Create single-EC2 Compose profile (`docker-compose.aws.yml`) + **AWS SSM Parameter Store** secrets (staying within ₹0–₹1,000/month).
- Add lightweight CI workflow (`mvn test`, `pytest`) and rehearse 5-minute live examiner demo.
- **Gate:** Fresh EC2 deployment passes `smoke-test.sh` + live fault-triage demo.
