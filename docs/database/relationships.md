# Database Relationships and Design

## Overview

PolicyFlow uses a **database-per-service** pattern on PostgreSQL (`init.sql` initializes `customerservice`, `policyservice`, `ratingservice`, `claimsservice`, and `auditservice`). In Stages 3–4, `sentinelops-ai` adds an incident/audit database (`sentinelops`) plus a persisted **ChromaDB** vector store.

---

## Service Data Ownership

| Service | Owned Tables (`docs/database/`) | Cross-Service References (IDs Only, No FK) |
|---|---|---|
| **Customer Service** | `customers`, `drivers`, `vehicles` | — (Source of truth for customer/driver/vehicle) |
| **Policy Service** | `quotes`, `policies`, `policy_versions`, `endorsements` | `customer_id` (validated synchronously via `CustomerClient`) |
| **Rating Service** | `rules`, `rule_versions`, `rule_executions` | `context_id` (e.g., `quote_id`) |
| **Claims Service** | `claims` | `policy_id`, `customer_id` (validated synchronously via `PolicyClient`) |
| **Audit Service** *(Stage 1 fix)* | `audit_events`, `processed_events` | Consumes Kafka events via JSON (`correlation_id`, `aggregate_id`) |
| **Risk Service** | In-memory POC (`risk_assessments` dict) | `claim_id` from `claim.events` |
| **SentinelOps AI** *(Stages 3–5)* | `incidents`, `remediation_approvals` + ChromaDB vectors | `correlation_id`, `trace_id`, service names |

---

## Cross-Service Communication Patterns (Actual + Planned)

### Synchronous REST (Protected by Resilience4j)
1. **Policy Service → Customer Service**: `GET /api/v1/customers/{id}` during quote creation (`CustomerClient` with timeout, 3 retries, and circuit breaker).
2. **Claims Service → Policy Service**: `GET /api/v1/policies/{id}` during FNOL claim creation (`PolicyClient` with timeout, 3 retries, and circuit breaker).

*(Note: `policy-service` currently accepts `premiumAmount` directly in `QuoteRequest` and does not call `rating-service` synchronously; `rating-service` is invoked via `/api/rules/evaluate/quote`.)*

### Asynchronous Kafka Events
- **`customer.events`**: `CustomerCreatedEvent`, `CustomerUpdatedEvent` (consumed by `policy-service` and `audit-service`).
- **`policy.events`**: `QuoteCreatedEvent`, `QuoteApprovedEvent`, `PolicyBoundEvent`, `PolicyActivatedEvent`, `PolicyVersionCreatedEvent` (consumed by `audit-service`).
- **`claim.events`**: `ClaimCreatedEvent` (consumed by `risk-service` and `audit-service`).
- **`risk.events`**: Produced by `risk-service` after scoring `ClaimCreatedEvent` (consumed by `audit-service`).

Every Kafka payload embeds `correlationId` (`X-Correlation-ID`), allowing **Audit Service** and **SentinelOps AI** to reconstruct end-to-end transaction timelines without shared databases.

---

## Schema Management Note

Services currently manage JPA tables with `spring.jpa.hibernate.ddl-auto: update` against per-service PostgreSQL databases, while `docs/database/*.sql` captures the reference relational schemas. No cross-service SQL joins are permitted.
