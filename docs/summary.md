# SentinelOps AI on PolicyFlow — Project Summary

## Overview

This repository implements **PolicyFlow** (a P&C personal auto insurance microservices testbed) as the foundation for **SentinelOps AI**, an MTech thesis project on **real-time Agentic AIOps** (incident detection, causal root cause analysis, business-impact attribution, and guardrailed runbook generation).

Instead of expanding insurance CRUD features or adding heavyweight infrastructure (Kubernetes, Keycloak, Vault, Next.js), the project freezes the core domain platform and focuses on **observability, fault tolerance, multi-agent AI triage, PII/citation guardrails, and controlled chaos/model evaluation** within **16 GB RAM** and **₹0–₹1,000/month**.

---

## Current Repository Structure

```text
insurance_domain_ms/
├── AGENTS.md                        # Cross-agent bootstrap guide
├── INSTRUCTION.md                   # Locked tech rules, constraints & guardrails
├── STATE.md                         # Live Stage 0–8 progress & blockers
├── README.md                        # End-to-end 2-loop flow & 12-week plan
├── docker-compose.yml               # Local orchestration (services + observability)
├── docker/postgres-init/init.sql    # Per-service PostgreSQL database creation
├── services/
│   ├── api-gateway/                 # Spring Cloud Gateway (:8090) + X-Correlation-ID
│   ├── customer-service/            # Customers, Drivers, Vehicles (:8081)
│   ├── policy-service/              # Quotes, Policies, Versions, Endorsements (:8080)
│   ├── rating-service/              # Rules Engine & Rule Versions (:8082)
│   ├── claims-service/              # FNOL Claims & Policy Validation (:8083)
│   ├── audit-service/               # Kafka Audit Consumer (:8084) [Blocked — Stage 1]
│   ├── risk-service/                # Python FastAPI Claim Risk POC (:8000)
│   └── sentinelops-ai/              # [Stages 3–5] LangGraph + ChromaDB + Groq AI
├── observability/
│   ├── prometheus/                  # Scrape config + 8 alert rules
│   └── grafana/                     # Provisioned datasources & overview dashboard
├── testscript/                      # 6 automated bash smoke/resilience/obs scripts
└── docs/
    ├── adr/                         # Architecture Decision Records (ADR-001..008)
    ├── api/                         # Actual REST API specifications
    ├── architecture/                # Mermaid diagrams, roadmap & repo map
    ├── database/                    # PostgreSQL schemas & data ownership
    └── mtech-proposal/              # Examiner guide, state assessment, stage gates
```

---

## What Is Built vs. Planned

- **Built (~85% of PolicyFlow Core + ~75% of Observability):**
  - 5 core Java services (`api-gateway`, `customer`, `policy`, `rating`, `claims`) + 1 Python FastAPI (`risk-service`).
  - Resilience4j timeouts, retries, and circuit breakers (`CustomerClient`, `PolicyClient`).
  - End-to-end `X-Correlation-ID` propagation across gateway, HTTP headers, MDC logs, and Kafka payloads.
  - OpenTelemetry Java Agent → **Jaeger** (`16686`), **Prometheus** (`9090`) + Kafka/Postgres/Redis exporters + **Grafana** (`3000`).
- **Remaining Work (12-Week Stage 0–8 Plan):**
  - **Stage 1:** Fix `audit-service` build blocker, return `409` on duplicate email, wire Redis rule caching in `rating-service`.
  - **Stage 2:** Add structured JSON logs + **Loki/Promtail** + **Alertmanager** webhook.
  - **Stages 3–5:** Build `services/sentinelops-ai` (ChromaDB `bge-small-en-v1.5` + LangGraph 5-agent pipeline + **Groq** LLM + PII/Citation/HITL guardrails + gateway auth).
  - **Stages 6–8:** `k6` load + 8 fault-injection scenarios, **Stage 7** ablation (**Groq vs. Gemini** & log-only baselines), and lean single-EC2 AWS deployment.
