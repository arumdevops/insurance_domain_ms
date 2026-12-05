# SentinelOps AI on PolicyFlow

**Agentic AIOps Platform for Real-Time Incident Triage, Causal Root Cause Analysis, and Business-Impact Assessment on Insurance Microservices**

> **MTech Thesis Project (12-Week Scope)**  
> Built on top of the **PolicyFlow** P&C personal auto insurance microservices platform, **SentinelOps AI** adds a multi-agent LangGraph AIOps layer with Retrieval-Augmented Generation (RAG), Correlation-ID multi-modal evidence fusion, business-impact estimation, and enterprise PII/citation guardrails.

---

## 1. End-to-End Architecture & Flow Picture

The platform runs **two connected loops**: live insurance domain traffic (**Loop A**) and real-time AI incident triage (**Loop B**).

```text
====================================================================================
LOOP A: POLICYFLOW INSURANCE PLATFORM (Synchronous REST + Asynchronous Kafka)
====================================================================================

  Client / k6 Load
         │
         ▼
  ┌─────────────────┐   stamps X-Correlation-ID (HTTP headers, MDC logs, Kafka JSON)
  │   API Gateway   │   Port: 8090  (Spring Cloud Gateway)
  └────────┬────────┘
           │  Rewrites /api/* ──► /api/api/v1/*
           ├──────────────────┬──────────────────┬──────────────────┬───────────────
           ▼                  ▼                  ▼                  ▼
  ┌─────────────────┐ ┌───────────────┐ ┌────────────────┐ ┌───────────────┐
  │Customer Service │ │Policy Service │ │ Rating Service │ │Claims Service │
  │     (:8081)     │ │    (:8080)    │ │    (:8082)     │ │    (:8083)    │
  │ Customer/Driver │ │ Quotes/Policy │ │ Rules Engine   │ │ FNOL Claims   │
  │ /Vehicle CRUD   │ │ Versions/End. │ │ (+Redis cache) │ │               │
  └────────┬────────┘ └───────┬───────┘ └───────┬────────┘ └───────┬───────┘
           │                  │ RestClient      │                  │ RestClient
           │                  │ +Resilience4j   │                  │ +Resilience4j
           │                  ▼                 │                  ▼
           │          (validates Customer)      │          (validates Policy)
           │                                    │
           ├──────────► Kafka (customer.events, policy.events, claim.events) ◄──────┘
           │                  │                                    │
           │                  ▼                                    ▼
           │          ┌───────────────┐                    ┌───────────────┐
           │          │ Audit Service │                    │ Risk Service  │
           │          │    (:8084)    │                    │    (:8000)    │
           │          │ [Needs Fix]   │                    │ FastAPI / ML  │
           │          └───────────────┘                    └───────────────┘
           ▼
     PostgreSQL (per-service DBs) + Redis (:6379)

====================================================================================
TELEMETRY & OBSERVABILITY BUS (Metrics + Traces + Logs)
====================================================================================

  All Services ──► OpenTelemetry Agent ──► Jaeger (:16686)        [Distributed Traces]
               ──► Micrometer /metrics ──► Prometheus (:9090)     [Metrics + Alerts]
               ──► JSON stdout         ──► Promtail ──► Loki      [Logs - Stage 2]
               ──► Grafana (:3000)                                [Unified Dashboards]

====================================================================================
LOOP B: SENTINELOPS AI TRIAGE LAYER (Stages 3–5 · LangGraph + ChromaDB + Groq)
====================================================================================

  Alertmanager Webhook (<30s on 5xx / CircuitBreakerOpen / ServiceDown / KafkaLag)
         │
         ▼
  ┌──────────────────┐
  │ 1. Observe Agent │  Reads alert + identifies failing X-Correlation-IDs / traceIds
  └────────┬─────────┘
           ▼
  ┌──────────────────┐
  │   2. RAG Agent   │  Retrieves ADRs, runbooks & past incidents (ChromaDB + bge-small)
  └────────┬─────────┘
           ▼
  ┌──────────────────────────────────────────────────────────────────────────────┐
  │ Telemetry Fetch + Pre-LLM PII Redaction Guardrail                            │
  │  • Fetches Jaeger trace DAG + Loki error logs + Prometheus metrics/Kafka lag │
  │  • Scrubs PII (email, phone, DOB, licenseNumber, VIN) BEFORE Groq API call   │
  └────────┬─────────────────────────────────────────────────────────────────────┘
           ▼
  ┌──────────────────┐
  │  3. RCA Agent    │  Groq LLM (Llama/Qwen) determines root cause vs symptoms
  └────────┬─────────┘
           ▼
  ┌──────────────────┐
  │ 4. Impact Agent  │  Maps failing service to Insurance KPIs (Quotes/Claims at risk)
  └────────┬─────────┘
           ▼
  ┌──────────────────┐
  │ 5. Runbook +     │  Verifies trace/doc citations; writes incident audit record;
  │    HITL Gate     │  queues state-changing actions for Human Approval
  └──────────────────┘
```

---

## 2. Locked Project Scope (What We Build vs. What We Cut)

To deliver high research novelty within **12 weeks**, **16 GB RAM**, and **₹0–₹1,000/month**, scope is strictly locked:

### In Scope (Core MTech Deliverables)
- **Stabilized Insurance Testbed**: Fix `audit-service`, clean duplicate-email `409` handling, wire Redis rule caching in `rating-service`, cap JVM heaps (`-Xmx384m`).
- **Full Observability Triad**: Add structured JSON logs + **Loki/Promtail** + **Alertmanager** webhook alongside existing Prometheus, Grafana, and Jaeger.
- **SentinelOps AI (LangGraph + ChromaDB + Groq)**: 5-agent real-time triage (`Observe`, `RAG`, `RCA`, `Business Impact`, `Runbook`) using `BAAI/bge-small-en-v1.5` embeddings and **Groq** as the baseline LLM.
- **Enterprise Guardrails & Lightweight Auth**: Pre-LLM PII scrubber, prompt-injection delimiters, citation verifier, HITL action approval, and lightweight gateway JWT/API-key auth.
- **Controlled Fault-Injection & Evaluation Benchmark**: `k6` traffic + 8 repeatable Docker/network fault scenarios, plus **Stage 7** ablation comparing **Log-only**, **Single-RAG**, **Groq Multi-Agent**, and **Gemini Flash/Flash-Lite**.
- **Lean AWS Cloud Demo**: Single-EC2 Docker Compose profile + AWS SSM Parameter Store (free tier).

### Out of Scope (Explicitly Excluded to Protect Timeline & Budget)
- ❌ **No new insurance business features** (no UI portal, no complex SpEL engine, no real ML fraud training in `risk-service`).
- ❌ **No Kubernetes / EKS / Terraform / Helm / LitmusChaos** (use Docker Compose + Docker/Toxiproxy chaos scripts).
- ❌ **No Keycloak or HashiCorp Vault** (use lightweight gateway JWT filter + `.env`/Docker Secrets locally + AWS SSM in cloud).
- ❌ **No local large LLMs** (stay on Groq / Gemini APIs to fit 16 GB RAM).
- ❌ **No unapproved autonomous infrastructure mutations** (all remediation actions require HITL confirmation).

---

## 3. Current Repository State

| Layer | Status | Details |
|---|---|---|
| **Core Insurance Services** | ~85% Built | `api-gateway` (`8090`), `customer-service` (`8081`), `policy-service` (`8080`), `rating-service` (`8082`), `claims-service` (`8083`), `risk-service` (`8000`). |
| **Broken / Partial Items** | Needs Stage 1 | `audit-service` (`8084`) is behind `profiles: ["audit"]` and fails compile (cross-service imports + missing `ProcessedEventDto`/`ProcessedEventMapper`); Redis in `rating-service` is unused. |
| **Metrics & Tracing** | Built | OTel Java Agent → Jaeger (`16686`); Prometheus (`9090`) + Kafka/Postgres/Redis exporters + `alerts.yml` + Grafana (`3000`). |
| **Log Aggregation (Loki)** | Missing | Scheduled for **Stage 2** (JSON logs + Promtail + Loki + Alertmanager). |
| **Agentic AI (`sentinelops-ai`)** | 0% Built | Scheduled for **Stages 3–5**. |

---

## 4. 12-Week Execution Plan & Gate Summary

Detailed commands and pass/fail criteria for every stage live in [03-EXACT-EXECUTION-PLAN-AND-TESTS.md](file:///c:/Users/Arumugam/insurance_domain_ms/docs/mtech-proposal/03-EXACT-EXECUTION-PLAN-AND-TESTS.md).

| Weeks | Stage | Deliverable | Exit Gate Test |
|---|---|---|---|
| **Week 1** | **Stage 0** | Baseline bring-up + `-Xmx384m` RAM caps | All 6 `testscript/*.sh` pass (`Failed: 0`) |
| **Week 1–2** | **Stage 1** | Fix `audit-service`, HTTP `409` handler, Redis `@Cacheable` | `mvn test` passes; audit DB & Redis keys verified |
| **Week 2** | **Stage 2** | JSON logging + **Loki/Promtail** + **Alertmanager** webhook | Query logs by `X-Correlation-ID` in Loki; alert fires ≤30s |
| **Week 3** | **Stage 3** | `sentinelops-ai` skeleton + **ChromaDB** (`bge-small-en-v1.5`) | `Recall@3 ≥ 80%` on 10 incident queries |
| **Week 4–5** | **Stage 4** | **LangGraph 5-Agent** workflow + **Groq** + Jaeger/Loki/Prom tools | Live `customer-service` outage diagnosed accurately in ≤15s |
| **Week 6–7** | **Stage 5** | PII scrubber, injection delimiters, citation verifier, HITL, JWT | `0%` PII leakage; injection ignored; unauth returns `401` |
| **Week 8–9** | **Stage 6** | `k6` load generator + 8 repeatable fault-injection scripts | `100%` fault detection; `≥87.5%` Top-1 RCA; `8/8` recovery |
| **Week 10** | **Stage 7** | Multi-model & ablation eval (**Groq vs. Gemini** & baselines) | Reproducible CSV/charts (Accuracy, MTTI, Cost, Safety) |
| **Week 11–12** | **Stage 8** | Lean single-EC2 AWS deploy + GitHub Actions CI + Thesis | Clean EC2 `smoke-test.sh` + live 5-min demo rehearsal |

---

## 5. MTech Novelty Pillars (Keep Constant Across All Stages)

1. **Correlation-ID Causal Multi-Modal Fusion:** Joins Prometheus metrics + Jaeger trace DAG + Loki logs + Kafka lag via `X-Correlation-ID` before calling the LLM.
2. **Insurance Business-Impact Attribution:** Translates technical faults into domain SLA impact (e.g., *New Quotes blocked vs. Claims unaffected*).
3. **Compliance-First Guardrails:** Deterministic PII redaction before external LLM inference, prompt-injection isolation, citation verification, and HITL gating.
4. **Controlled Chaos & Cross-Model Ablation:** Quantitative evaluation across 8 fault types comparing Log-only, Single-RAG, Groq Multi-Agent, and Gemini Flash/Flash-Lite.

---

## 6. Quick Start & Existing Verification Scripts

```bash
# Start current PolicyFlow + Observability stack
docker compose up -d --build

# Run baseline verification scripts (Git Bash / WSL)
bash testscript/smoke-test.sh
bash testscript/policy-test.sh
bash testscript/claims-test.sh
bash testscript/gateway-test.sh
bash testscript/observability-test.sh
bash testscript/resilience-test.sh
```

**Local Ports:**
- API Gateway: `8090` · Policy: `8080` · Customer: `8081` · Rating: `8082` · Claims: `8083` · Audit (after Stage 1): `8084` · Risk: `8000`
- Prometheus: `9090` · Grafana: `3000` (`admin`/`admin`) · Jaeger: `16686`

---

## 7. Repository & LLM Planning Files

- [AGENTS.md](file:///c:/Users/Arumugam/insurance_domain_ms/AGENTS.md) — Quick bootstrap context for any AI coding assistant
- [INSTRUCTION.md](file:///c:/Users/Arumugam/insurance_domain_ms/INSTRUCTION.md) — Strict engineering rules, scope lock, guardrails, and LLM operating protocol
- [STATE.md](file:///c:/Users/Arumugam/insurance_domain_ms/STATE.md) — Live stage tracker, current status, blockers, and exact next step
- [docs/mtech-proposal/01-EXAMINER-PROPOSAL-GUIDE.md](file:///c:/Users/Arumugam/insurance_domain_ms/docs/mtech-proposal/01-EXAMINER-PROPOSAL-GUIDE.md) — Non-domain examiner walkthrough & 5-minute demo script
- [docs/mtech-proposal/02-CURRENT-STATE-ASSESSMENT.md](file:///c:/Users/Arumugam/insurance_domain_ms/docs/mtech-proposal/02-CURRENT-STATE-ASSESSMENT.md) — Detailed codebase audit
- [docs/mtech-proposal/03-EXACT-EXECUTION-PLAN-AND-TESTS.md](file:///c:/Users/Arumugam/insurance_domain_ms/docs/mtech-proposal/03-EXACT-EXECUTION-PLAN-AND-TESTS.md) — Full Stage 0–8 task list and exit gate tests
