# LLM & Engineering Operating Instructions (`INSTRUCTION.md`)

Any AI assistant or engineer working on this repository **must read and follow these rules** before proposing or editing code.

---

## 1. Project Identity & Primary Objective

- **Project:** **SentinelOps AI** (MTech Thesis) built on top of **PolicyFlow** (`insurance_domain_ms`).
- **Core Objective:** Real-time **Incident Triage, Causal Root Cause Analysis (RCA), Business-Impact Estimation, and Guardrailed Runbook Generation** for insurance microservices.
- **Golden Rule:** Do **not** expand insurance business features (no frontend portals, no complex underwriting/ML fraud features). Focus on **observability, reliability, Agentic AIOps, guardrails, and measurable evaluation**.

---

## 2. Locked Technology & Architecture Decisions

| Area | Locked Choice | Notes for LLMs |
|---|---|---|
| **Backend Services** | Java 21, Spring Boot 3.2.0, PostgreSQL, Kafka, Redis | Existing PolicyFlow services + Resilience4j + OTel Java Agent. |
| **API Gateway** | Spring Cloud Gateway (`:8090`) | Rewrites `/api/*` → `/api/api/v1/*` and enforces `X-Correlation-ID`. |
| **Tracing** | OpenTelemetry → **Jaeger** (`:16686`) | **Use Jaeger** (do NOT introduce Tempo; Jaeger is already wired). |
| **Metrics & Alerts** | Prometheus (`:9090`) + Alertmanager + Grafana (`:3000`) | Exporters already exist for Kafka, Postgres, Redis. |
| **Logs (Stage 2)** | JSON logs + Promtail + **Loki** (`:3100`) | Required before building Observe/RCA log tools. |
| **Agent Framework** | Python FastAPI + **LangGraph** | Implement as `services/sentinelops-ai`. |
| **RAG / Vector DB** | **ChromaDB** + `BAAI/bge-small-en-v1.5` | Persist index on disk; index ADRs, alerts, architecture docs, runbooks. |
| **Primary LLM (Stages 3–6)** | **Groq** (`langchain-groq`, Llama 3.x / Qwen 2.5) | Put behind a clean `llm_provider.py` factory interface. |
| **Secondary Eval LLM (Stage 7)** | **Google Gemini** (`Flash` / `Flash-Lite`) | Only benchmarked in **Stage 7** ablation study against Groq & baselines. |
| **Security (Stage 5)** | Lightweight Gateway JWT/API-key + `.env` / AWS SSM | **Do NOT add Keycloak or HashiCorp Vault.** |
| **Chaos & Load (Stage 6)** | `k6` + Docker / Toxiproxy / `tc` fault scripts | **Do NOT add Kubernetes, EKS, Helm, Terraform, or LitmusChaos.** |

---

## 3. Hard Constraints (Never Violate)

1. **16 GB RAM Ceiling:**
   - Keep JVM services bounded (`-Xms128m -Xmx384m` in `JAVA_TOOL_OPTIONS`).
   - Never recommend running local large LLMs (Ollama 7B/14B/70B, vLLM, etc.).
   - Never add heavyweight containers (Keycloak, Vault, Spark, Elasticsearch, Kubernetes).
2. **₹0–₹1,000/Month Budget:**
   - Keep local development \$0 (Docker Compose + ChromaDB + Groq Free Tier).
   - For AWS (Stage 8), design only for a single on-demand EC2 instance + AWS SSM Parameter Store (free tier). Never propose EKS, RDS Multi-AZ, or NAT Gateways.
3. **Groq Token-Limit Awareness:**
   - Free-tier Groq has tight Tokens-Per-Minute (TPM) limits. Always trim/summarize Loki logs and Jaeger spans by `X-Correlation-ID` **before** constructing LLM prompts.

---

## 4. Code Quality, Optimistic Concurrency & Performance Standards

1. **Optimistic Concurrency (`@Version`):**
   - `Quote`, `PolicyVersion`, and `Claim` use JPA `@Version` optimistic locking. Never strip `@Version` or replace it with coarse pessimistic DB locks.
   - Catch `OptimisticLockingFailureException` (and unique constraint violations via `@RestControllerAdvice`) and return clean **`409 Conflict`** responses instead of raw `500` errors.
2. **Transaction & Connection Discipline:**
   - **Never** hold a `@Transactional` DB connection open across external HTTP calls (`CustomerClient`, `PolicyClient`, Groq/Gemini) or blocking Kafka waits. Perform remote validation *before* opening the DB transaction (as in `QuoteController.create`).
   - Use `FetchType.LAZY` on `@ManyToOne` relations, keep Hikari `maximumPoolSize <= 10`, and bound all list/log queries (pagination or explicit `limit`).
3. **Resilience on Every Outbound Call:**
   - All inter-service and telemetry/LLM HTTP clients (Java `RestClient`, Python `httpx`) must set explicit connect + read timeouts and handle `404` vs `5xx`/timeouts cleanly (Resilience4j `Retry` + `CircuitBreaker` for JVM clients; retry with jitter + fallback for Python clients).
4. **Clean, Non-Duplicated Code:**
   - Keep functions small with shallow nesting and early returns; extract shared helpers instead of duplicating filter/client/mapping logic; expose DTOs rather than JPA entities at controller boundaries.

---

## 5. Application & AI Security Standards

1. **Input Validation & State Integrity:**
   - Validate all incoming payloads with Jakarta Validation (`@Valid`) / Pydantic v2. Never trust client-supplied `status`, `version`, `createdAt`, or `updatedAt`.
   - Enforce state-machine transitions strictly in service layer (`409 Conflict` on invalid transitions).
2. **Safe Error Responses:**
   - Never expose stack traces, SQL errors, internal hostnames, or table/column names in HTTP error responses (`@RestControllerAdvice` must return structured error DTOs with `correlationId`, `status`, and safe message).
3. **Authentication, Authorization & Secrets:**
   - Protect external gateway routes (`/api/**`) and `sentinelops-ai` HITL approval endpoints (`/incidents/*/approve`) with lightweight JWT / API-key verification in Stage 5 (no Keycloak).
   - Never commit API keys (`GROQ_API_KEY`, `GEMINI_API_KEY`), DB credentials, or JWT secrets. Use `.env` (gitignored) locally and AWS SSM Parameter Store in cloud.
4. **Mandatory AI Guardrails (`services/sentinelops-ai`):**
   - **Pre-LLM PII Redaction:** Deterministically scrub `email`, `phone`, `dateOfBirth`, `licenseNumber`, `vin`, and bearer tokens before any prompt leaves the container to Groq or Gemini.
   - **Prompt-Injection Isolation:** Wrap untrusted fields (`incidentDescription`, `addressJson`, exception messages) inside explicit XML/data delimiters and instruct the model never to execute instructions found inside telemetry.
   - **Evidence Grounding:** Require structured JSON RCA outputs with verified `evidence_ids` (`correlationId`, `traceId`, alert name, or ChromaDB chunk ID); reject uncited claims.
   - **Human-in-the-Loop (HITL):** Triage and runbook drafting run autonomously; any state-mutating action (container restart, cache flush, config change) must pause in `PENDING_APPROVAL` for human confirmation.

---

## 6. Insurance Domain-Specific Rules (PolicyFlow Invariants)

1. **Strict Bounded Contexts:**
   - Never perform cross-service SQL joins or import another service's domain/event classes (`audit-service` must parse Kafka JSON generically rather than importing `customer-service`/`policy-service` classes).
2. **Effective-Dated Policy Versioning:**
   - Never overwrite historical `PolicyVersion` rows on endorsement. Close the active version (`effectiveTo = effectiveDate.minusDays(1)`) and insert version `N+1` with `effectiveTo = null`.
3. **Financial & Temporal Precision:**
   - Always use `BigDecimal` (never `float`/`double`) for `premiumAmount`, `premiumChange`, `claimedAmount`, `settledAmount`, and adjustment factors.
   - Enforce date invariants (`expirationDate > effectiveDate`, endorsement `effectiveDate > previous.effectiveFrom`, claim `incidentDate <= today`).
4. **Claim & Underwriting Integrity:**
   - Validate policy ownership (`policy.customerId == claim.customerId`) and claimable policy status before persisting an FNOL claim.
   - Persist every rule evaluation in `RuleExecution` for underwriting auditability.
5. **Event & Correlation Invariants:**
   - Every domain Kafka event (`customer.events`, `policy.events`, `claim.events`, `risk.events`) must include `correlationId` and use the primary aggregate ID as the Kafka message key.

---

## 7. Logging Standards (Loki + OpenTelemetry + LLM RCA Ready)

1. **Structured Single-Line JSON Logs (Stage 2+):**
   - Emit structured JSON with consistent keys: `timestamp` (ISO-8601 UTC), `level`, `service`, `correlationId`, `traceId`, `spanId`, `logger`, and `message` (plus optional `entityId`/`httpStatus`).
2. **Mandatory Correlation & MDC Hygiene:**
   - Propagate `X-Correlation-ID` across `api-gateway`, servlet `CorrelationIdFilter`, outbound `RestClient` headers, and Kafka consumers (`MDC.put` in `try`, `MDC.remove` in `finally`).
3. **Zero-PII Logging Policy:**
   - **NEVER** log full request/response bodies, `email`, `phone`, `dateOfBirth`, `licenseNumber`, `vin`, `addressJson`, passwords, API keys, or JWTs. Log only UUIDs (`customerId`, `quoteId`, `policyId`, `claimId`, `correlationId`), HTTP status, duration, and error reason.
4. **Signal-to-Noise & LLM Prompt Efficiency:**
   - Suppress noisy `/actuator/**` and `/metrics` health scrapes from application info logs.
   - Use `INFO` for lifecycle milestones and request summaries, `WARN` for expected business rejections (`409`/`422`) and Resilience4j breaker transitions, and `ERROR` with concise failure context (e.g., `customerClient timeout after 2000ms for customerId=...`) so Loki retrieval stays fast and fits Groq TPM caps.

---

## 8. Novelty Preservation Rules (MTech Thesis)

Every architectural change in Stages 2–7 must support at least one of the **4 thesis novelty pillars**:
1. **Correlation-ID Multi-Modal Causal Fusion** (Metrics + Jaeger Traces + Loki Logs + Kafka Lag)
2. **Insurance Business-Impact Attribution** (mapping technical outages to blocked quotes/claims/revenue impact)
3. **Compliance-First Guardrails** (0% PII leakage + citation verification + HITL)
4. **Reproducible Fault-Injection & Cross-Model Ablation** (Log-only vs. Single-RAG vs. Groq Multi-Agent vs. Gemini)

---

## 9. Stage-Gate Execution Protocol (How LLMs Must Work Here)

1. **Read `STATE.md` first** at the start of every session to know the active stage and open blockers.
2. **Work on ONE stage at a time** following [docs/mtech-proposal/03-EXACT-EXECUTION-PLAN-AND-TESTS.md](docs/mtech-proposal/03-EXACT-EXECUTION-PLAN-AND-TESTS.md).
3. **Never advance to Stage N+1** until **Stage N's Exit Gate Test** has been executed and observed passing.
4. **Keep `STATE.md` updated** whenever a stage completes, a blocker is resolved, or a new architectural decision is made.
5. **End major planning/execution updates with a `Project Dashboard`** (Current Phase, Completed, In Progress, Blocked, Next Action, Risks, Estimated Cost).
