# ADR-008: SentinelOps AI — Agentic AIOps Layer (LangGraph + ChromaDB + Groq)

## Status
Accepted (Stages 3–7 Implementation Target)

## Context
Microservice failures in PolicyFlow trigger cascading alerts across `api-gateway`, `policy-service`, `claims-service`, and downstream services. An MTech-grade AIOps layer is needed to detect anomalies in near-real time, correlate metrics/traces/logs, quantify insurance business impact, and generate grounded remediation runbooks within an **8 GB RAM / 4 CPU Docker limit** and **₹0–₹1,000/month**.

## Decision
We will implement `services/sentinelops-ai` in Python FastAPI with:
1. **Orchestration:** **LangGraph** stateful multi-agent workflow (`Observe → RAG → RCA → Business Impact → Runbook`).
2. **Vector Store & Embeddings:** **ChromaDB** (disk-persisted) with **`BAAI/bge-small-en-v1.5`** (~130 MB CPU-friendly embedding model).
3. **Telemetry Sources:** **Prometheus** (PromQL + Alertmanager webhook), **Jaeger** (OTel trace DAGs), and **Loki** (structured JSON logs indexed by `X-Correlation-ID`).
4. **LLM Strategy:**
   - **Stages 3–6 Baseline:** **Groq API** (`langchain-groq`, Llama 3.x / Qwen 2.5) behind a pluggable `llm_provider` interface.
   - **Stage 7 Evaluation:** Benchmark the full pipeline on **Groq** against log-only and single-RAG baselines; **Google Gemini** (`Flash` / `Flash-Lite`) is an optional stretch run. See ADR-009.
5. **Mandatory Guardrails:**
   - Deterministic **pre-LLM PII redaction** (`email`, `phone`, `dateOfBirth`, `licenseNumber`, `vin`, tokens).
   - **Prompt-injection delimiters** around untrusted log payloads.
   - **Citation verification** requiring every RCA claim to reference observed `correlationId`, `traceId`, alert name, or ChromaDB doc ID.
   - **Human-in-the-Loop (HITL)** approval before any state-mutating action.

## Consequences

### Benefits
- Zero local GPU requirement (fits an 8 GB / 4 CPU Docker limit and ₹0–₹1,000/month AWS budget).
- Multi-modal causal fusion via `X-Correlation-ID` reduces prompt token bloat (critical for Groq free-tier TPM caps) and improves RCA accuracy.
- Pluggable LLM adapter enables rigorous cross-model ablation experiments in Stage 7.

### Drawbacks
- External LLM inference requires strict PII scrubbing prior to API calls.
- Free-tier API rate limits require compact telemetry summarization and prompt-size caps.

## Related Decisions
- ADR-001: Microservices Architecture
- ADR-002: Kafka for Asynchronous Domain Events
- ADR-007: Synchronous REST vs Asynchronous Kafka Communication

## Date
2026-12-05
