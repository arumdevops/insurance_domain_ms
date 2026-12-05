# Implementation Roadmap (12-Week MTech Plan)

Aligns `docs/architecture/` with the locked scope in [ADR-009](../adr/009-scope-lock-and-resource-budget.md). Commands and gate tests live in [03-EXACT-EXECUTION-PLAN-AND-TESTS.md](../mtech-proposal/03-EXACT-EXECUTION-PLAN-AND-TESTS.md).

> **Scope Rule:** Business logic stays simple and frozen. No Kubernetes, Keycloak, Vault, Next.js, or `audit-service` revival. Docker is limited to 8 GB RAM and 4 CPUs.

| Weeks | Stage | Focus |
|---|---|---|
| 1 | 0 | Baseline, memory caps, 6 scripts pass |
| 1-2 | 1 | Redis cache, structured errors with `409`, Kafka correlation checks |
| 2-3 | 2 | JSON logs, Loki + Promtail, Alertmanager, fast alerts |
| 3-4 | 3 | `k6` traffic and the first 4 fault scripts with ground truth |
| 4-5 | 4 | Knowledge base and RAG (`Recall@3 >= 80%`) |
| 5-7 | 5 | Triage graph: deterministic collectors + 2 Groq LLM calls |
| 7-8 | 6 | PII scrubber, citation verifier, HITL, gateway API key |
| 8-10 | 7 | Remaining faults, 6 faults x 3 runs, baselines (Gemini optional) |
| 11-12 | 8 | Lean single-EC2 deploy, CI, thesis and demo |

Week ranges are indicative. The gate test, not the calendar, decides when a stage is done.
