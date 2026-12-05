# AI Agent Bootstrap (`AGENTS.md`)

Welcome. Before making any plan or code change in this repository, read these three files in order:

1. [INSTRUCTION.md](INSTRUCTION.md) — Mandatory rules, locked tech stack, scope exclusions, 16 GB RAM & ₹0–₹1k/mo constraints, AI guardrails, and stage-gate protocol.
2. [STATE.md](STATE.md) — Current active stage, what is already built, known blockers (`audit-service`, missing Loki), and the exact next task.
3. [docs/mtech-proposal/03-EXACT-EXECUTION-PLAN-AND-TESTS.md](docs/mtech-proposal/03-EXACT-EXECUTION-PLAN-AND-TESTS.md) — Full Stage 0–8 execution plan and mandatory exit gate tests.

## Quick Orientation

- **Platform:** PolicyFlow P&C insurance microservices (`api-gateway:8090`, `policy:8080`, `customer:8081`, `rating:8082`, `claims:8083`, `audit:8084 [blocked]`, `risk:8000`).
- **Gateway Path Rewrite:** External `/api/<resource>` rewrites to internal `/api/api/v1/<resource>`.
- **Observability:** Prometheus (`9090`), Grafana (`3000`), Jaeger (`16686`), OTel Java Agent, `X-Correlation-ID` across HTTP + MDC + Kafka.
- **Target AI Layer (Stages 3–5):** `services/sentinelops-ai` (Python FastAPI + LangGraph + ChromaDB `bge-small-en-v1.5` + **Groq LLM** baseline; **Gemini** evaluated in Stage 7).
- **Non-Goals:** Do not add Kubernetes/EKS, Keycloak, HashiCorp Vault, Next.js UI, or new insurance CRUD features.
