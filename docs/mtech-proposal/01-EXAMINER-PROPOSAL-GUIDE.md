# MTech Project Proposal: SentinelOps AI
**Agentic AIOps for Real-Time Incident Triage, Root Cause Analysis & Business-Impact Assessment on Insurance Microservices**

> **Who this guide is for:** Project Examiners and Reviewers (no prior insurance-domain or AIOps background assumed).

---

## 1. The Problem in Simple Terms

Imagine a digital **Car Insurance Platform** (like PolicyBazaar, Progressive, or Lemonade) running online 24/7. Behind one mobile app or website, it is actually split into **multiple small independent services** (microservices):

| Service | Real-World Role (Plain English) |
|---|---|
| **API Gateway** | The front reception desk that receives all user requests and routes them. |
| **Customer Service** | Stores customer profiles, driver licenses, and vehicle details (VIN, car model). |
| **Rating Service** | The "calculator & rulebook" (e.g., *under 18 = reject; under 25 = +25% premium*). |
| **Policy Service** | Creates quotes, approves policies, handles policy changes (endorsements), and keeps version history. |
| **Claims Service** | Handles accident reports (*First Notice of Loss / FNOL*) and checks if the policy is valid. |
| **Risk / Fraud Service** | Flags suspicious claims (`LOW`, `MEDIUM`, `HIGH` risk). |

### Why Do Failures Become Hard to Debug?
In a traditional single program, if something breaks, one error log tells you why. In microservices, **one small failure creates a domino effect**:

1. Suppose **Customer Service** crashes or slows down at 2:00 AM.
2. **Policy Service** tries to verify a customer before creating a quote, fails, and trips its safety switch (**Circuit Breaker**).
3. **API Gateway** starts returning `503 Service Unavailable` errors to users.
4. Monitoring tools fire **multiple alerts at once** (Gateway 5xx alert, Policy latency alert, Circuit Breaker alert, Service Down alert).

A human engineer (SRE) woken up at 2:00 AM must manually check **three separate places**—metrics charts, distributed request traces, and hundreds of lines of logs—while guessing **how much business revenue is being lost** and **which fix runbook applies**.

---

## 2. What This Project Builds: SentinelOps AI

**PolicyFlow** (the insurance microservices platform) is already built as our realistic enterprise testbed. On top of it, **SentinelOps AI** adds an **autonomous multi-agent AI diagnosis layer** using **LangGraph**, **ChromaDB** (vector memory), and **Groq LLM** (with a pluggable model layer so other LLMs like Gemini can be benchmarked in the evaluation phase).

Instead of one chatbot guessing from raw text, **five specialized AI agents** collaborate like a real Site Reliability Engineering (SRE) team:

```
   [Insurance Microservices] ──► Metrics (Prometheus) + Traces (Jaeger) + Logs (Loki)
                                                │
                                                ▼
   ┌────────────────────────────────────────────────────────────────────────────┐
   │                   SentinelOps AI (LangGraph Workflow)                      │
   │                                                                            │
   │  1. Observe Agent ──► Detects alert/anomaly & extracts X-Correlation-ID    │
   │          │                                                                 │
   │          ▼                                                                 │
   │  2. RAG Agent ──────► Searches ChromaDB (ADRs, runbooks, past incidents)   │
   │          │                                                                 │
   │          ▼                                                                 │
   │  3. RCA Agent ──────► Joins Metrics + Trace Tree + Logs → Root Cause       │
   │          │                                                                 │
   │          ▼                                                                 │
   │  4. Impact Agent ───► Maps fault to Insurance KPIs (blocked quotes/claims) │
   │          │                                                                 │
   │          ▼                                                                 │
   │  5. Runbook + Guardrails ──► Redacts PII, verifies citations, drafts fix   │
   └────────────────────────────────────────────────────────────────────────────┘
                                                │
                                                ▼
                     [SRE Engineer / Human-in-the-Loop Approval]
```

### Key Terminology (Quick Reference for Review)
- **Correlation ID (`X-Correlation-ID`)**: A unique tracking number stamped on every user request at the API Gateway (like a courier tracking number) so we can follow one request across all services, logs, and Kafka messages.
- **Circuit Breaker**: A safety mechanism (like a home electrical fuse) that stops calling a broken service immediately instead of letting requests pile up and crash everything.
- **RAG (Retrieval-Augmented Generation)**: Letting the AI look up our real system architecture docs and past incident reports in a vector database (**ChromaDB**) before answering, instead of guessing from memory.
- **PII Redaction Guardrail**: Automatically masking sensitive customer details (emails, phone numbers, driver's license numbers, VINs) *before* sending diagnostic logs to an external LLM API.

---

## 3. Why Is This Novel for an MTech Thesis?

Basic "alert → LLM summarizes logs" demos are common today. This project introduces **four measurable research contributions**:

1. **Causal Correlation-ID Multi-Modal Fusion (Traces + Metrics + Logs + Kafka Lag)**
   - Rather than searching noisy text logs alone, SentinelOps AI uses `X-Correlation-ID` to stitch together the **exact call path** (from Jaeger traces), **error logs** (from Loki), and **metric spikes** (from Prometheus) into a compact causal graph before LLM reasoning.
2. **Insurance Business-Impact Attribution**
   - Translates low-level technical errors into **domain impact**: distinguishing an outage blocking revenue-generating *New Quotes* from a delay in a background *Audit* consumer, and estimating affected quotes/claims per minute.
3. **Compliance-First Guardrails for Regulated Data**
   - Enforces **pre-LLM PII scrubbing** (0% customer data leakage), **prompt-injection isolation** for user-entered fields (like claim descriptions), **evidence-citation verification** (every AI claim must cite an observed trace ID, metric, or document ID), and **Human-in-the-Loop (HITL)** gating before any state-changing action.
4. **Controlled Fault-Injection & Cross-Model Benchmark**
   - Evaluates the system across **8–10 repeatable failure scenarios** (service crash, network latency, DB pool exhaustion, Kafka lag, bad rating rule) and runs an **ablation study**:
     - *Log-only LLM* vs. *Single-Agent RAG* vs. *Multi-Agent Causal Fusion*
     - *Groq (Llama/Qwen)* vs. *Gemini / alternative LLMs* (comparing **Top-1 RCA Accuracy, Time-to-Diagnose, Token Cost, and Safety**).

---

## 4. Current Readiness & Budget Discipline

- **Base Platform (`insurance_domain_ms`)**: Already implemented with 5 working domain services + API Gateway, Resilience4j circuit breakers, `X-Correlation-ID` propagation, OpenTelemetry + Jaeger tracing, Prometheus + Grafana dashboards, and automated bash smoke/resilience tests.
- **Hardware & Budget Constraints**: Designed to run smoothly on a laptop with Docker limited to **8 GB RAM and 4 CPUs** (Docker Compose) and deploy on AWS within **₹0–₹1,000/month** (using Groq free/low-cost API rather than expensive local GPUs).

---

## 5. Proposed 5-Minute Live Demo for Examiner

1. **Show Healthy Insurance Flow (1 min)**: Create a customer, generate a quote, bind a policy, and file a claim through the API Gateway (`:8090`), showing the single `X-Correlation-ID` flowing through Grafana/Jaeger.
2. **Inject a Real Failure (1 min)**: Stop `customer-service` (`docker compose stop customer-service`) and trigger quote requests → show `503 Service Unavailable`, the `customerClient` Circuit Breaker opening in Prometheus, and the alert firing.
3. **SentinelOps AI Real-Time Triage (2 min)**: Show the LangGraph workflow automatically pulling the redacted trace + logs + RAG runbook, identifying `customer-service` as the root cause (not `policy-service`), estimating blocked quote volume, and producing a citation-backed runbook.
4. **Verify Recovery & Audit (1 min)**: Restart `customer-service`, confirm automatic circuit-breaker recovery, and show the immutable incident + guardrail audit record.
