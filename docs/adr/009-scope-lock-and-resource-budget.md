# ADR-009: Scope Lock and Resource Budget

## Status
Accepted (2026-12-05)

## Context
The original plan assumed a 16 GB machine and grew to include an audit service, JWT, five LLM agents, eight faults with one run each, a Gemini stage and an AWS stage. Docker is limited to 8 GB RAM and 4 CPUs, and the insurance logic is only a testbed.

## Decisions
1. **Business logic stays simple.** PolicyFlow is a test subject, not an insurance product. No new business features.
2. **`audit-service` is parked.** It is off the RCA path and costs RAM. Compose, gateway and Prometheus entries are removed.
3. **Triage graph keeps five steps but only two are LLM calls.** Observe (fuse metrics, traces, logs, Kafka lag by `correlationId`) and RAG lookup are deterministic. RCA and Impact + Runbook are the LLM calls. This fits Groq free-tier limits and keeps the reasoning claim precise.
4. **Evaluation uses 6 faults x 3 runs**, not 8 faults x 1 run, because LLM output varies. Baselines: log-only, single-RAG, full pipeline. Gemini is an optional stretch run of the full pipeline.
5. **Auth is a simple API key filter at the gateway**, not full JWT.
6. **Order:** Redis cache, Loki and alerts first; then k6 and the first faults; then RAG and agents; then guardrails; then remaining faults and evaluation; AWS last.
7. **AWS stays, kept narrow:** one on-demand EC2 instance sized to match the local memory (8 GB; 2 vCPU vs 4 locally), the same compose file plus an override, secrets in SSM Parameter Store, stopped when idle.

## Resource rules
- Docker Desktop stays at 8 GB / 4 CPUs. Raise it only after a measured requirement does not fit, and record why in `STATE.md`.
- WSL2 is configured with `swap=2GB`. Swap hides memory pressure and is slow, so the budget is the 8 GB of RAM; do not rely on swap.
- WSL2 is configured with `swap=2GB`. Swap hides memory pressure and is slow, so the budget is the 8 GB of RAM; do not rely on swap.
- Every container has a `mem_limit`. JVMs run with `-Xms128m -Xmx384m -XX:+UseSerialGC`.
- k6 runs on the host with at most 10 virtual users.
- Check `docker stats --no-stream` before adding any container.

## Consequences
- Fewer moving parts and a smaller evidence set that is more repeatable.
- Results must state the environment (8 GB, 4 CPUs) because latency numbers depend on it.
