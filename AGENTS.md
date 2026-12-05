# AI Agent Bootstrap (`AGENTS.md`)

Welcome. Before making any plan or code change in this repository, read these three files in order:

1. [INSTRUCTION.md](INSTRUCTION.md) — Mandatory rules, locked tech stack, scope exclusions, 8 GB Docker / 4 CPU & ₹0–₹1k/mo constraints, AI guardrails, and stage-gate protocol.
2. [STATE.md](STATE.md) — Current active stage, what is already built, known issues (missing Loki, no tests in policy/claims; `audit-service` is parked), and the exact next task.
3. [docs/mtech-proposal/03-EXACT-EXECUTION-PLAN-AND-TESTS.md](docs/mtech-proposal/03-EXACT-EXECUTION-PLAN-AND-TESTS.md) — Full Stage 0–8 execution plan and mandatory exit gate tests.

## Quick Orientation

- **Platform:** PolicyFlow P&C insurance microservices (`api-gateway:8090`, `policy:8080`, `customer:8081`, `rating:8082`, `claims:8083`, `risk:8000`).
- **Gateway Path Rewrite:** External `/api/<resource>` rewrites to internal `/api/api/v1/<resource>`.
- **Observability:** Prometheus (`9090`), Grafana (`3000`), Jaeger (`16686`), OTel Java Agent, `X-Correlation-ID` across HTTP + MDC + Kafka.
- **Target AI Layer (Stages 4–6):** `services/sentinelops-ai` (Python FastAPI + LangGraph + ChromaDB `bge-small-en-v1.5` + **Groq LLM** baseline; **Gemini** evaluated in Stage 7).
- **Non-Goals:** Do not add Kubernetes/EKS, Keycloak, HashiCorp Vault, Next.js UI, or new insurance CRUD features.
- **Scope Lock:** [docs/adr/009-scope-lock-and-resource-budget.md](docs/adr/009-scope-lock-and-resource-budget.md). Docker is limited to 8 GB RAM and 4 CPUs; business logic stays simple.
