# API Specification Overview

This document lists the actual REST APIs exposed through `api-gateway` (`:8090`) and each microservice in the **SentinelOps AI + PolicyFlow** platform.

---

## Gateway Routing & Correlation IDs

- **Gateway Base URL:** `http://localhost:8090/api/...`
- **Path Rewrite:** External `/api/<resource>` rewrites to internal `/api/api/v1/<resource>` on the Spring Boot services (because each Java service configures `server.servlet.context-path: /api` and `@RequestMapping("/api/v1/...")`).
- **Correlation Header:** `X-Correlation-ID` (UUID). If omitted or invalid, `api-gateway` generates a UUID, forwards it downstream, logs it in MDC, includes it in Kafka events, and returns it in the response header.
- **Authentication (Stage 5):** Lightweight JWT/API-key enforcement will be added at `api-gateway` in Stage 5 (no Keycloak).

---

## Customer Service (`:8081` · Gateway `/api/customers`)

### Customers
- `POST /api/customers` — Create customer (`201 Created`)
- `GET /api/customers/{customerId}` — Get customer by UUID (`200 OK` / `404 Not Found`)
- `GET /api/customers/email/{email}` — Lookup customer by email (`200 OK` / `404 Not Found`)
- `PUT /api/customers/{customerId}` — Update customer (`200 OK` / `404 Not Found`)

### Drivers & Vehicles
- `POST /api/customers/{customerId}/drivers` — Add driver to customer (`201 Created`)
- `GET /api/customers/{customerId}/drivers` — List customer drivers (`200 OK`)
- `GET /api/customers/{customerId}/drivers/{driverId}` — Get driver (`200 OK` / `404`)
- `GET /api/customers/{customerId}/drivers/license/{licenseNumber}` — Get driver by license (`200 OK` / `404`)
- `PUT /api/customers/{customerId}/drivers/{driverId}` — Update driver (`200 OK` / `404`)
- `POST /api/customers/{customerId}/vehicles` — Add vehicle (`201 Created`)
- `GET /api/customers/{customerId}/vehicles` — List customer vehicles (`200 OK`)
- `GET /api/customers/{customerId}/vehicles/{vehicleId}` — Get vehicle (`200 OK` / `404`)
- `GET /api/customers/{customerId}/vehicles/vin/{vin}` — Get vehicle by VIN (`200 OK` / `404`)
- `PUT /api/customers/{customerId}/vehicles/{vehicleId}` — Update vehicle (`200 OK` / `404`)

---

## Policy Service (`:8080` · Gateway `/api/quotes`, `/api/policies`)

### Quotes
- `POST /api/quotes` — Create quote (`201 Created`; validates `customerId` synchronously against `customer-service` via Resilience4j `CustomerClient`, returning `422` if unknown or `503` if `customer-service` is down)
- `GET /api/quotes/{id}` — Get quote (`200 OK` / `404`)
- `POST /api/quotes/{id}/submit` — `QUOTED` → `UNDERWRITING` (`200 OK` / `409 Conflict`)
- `POST /api/quotes/{id}/approve` — `UNDERWRITING` → `APPROVED` (`200 OK` / `409 Conflict`)
- `POST /api/quotes/{id}/bind` — `APPROVED` → `BOUND`, creates `Policy` + `PolicyVersion` v1 (`200 OK` / `409 Conflict`)
- `POST /api/quotes/{id}/cancel` — Reject quote if not `BOUND`/`REJECTED` (`200 OK` / `409 Conflict`)

### Policies & Effective-Dated Versioning
- `GET /api/policies/{id}` — Get policy (`200 OK` / `404`)
- `POST /api/policies/{id}/activate` — `BOUND` → `ACTIVE` (`200 OK` / `409`)
- `POST /api/policies/{id}/cancel` — `BOUND`/`ACTIVE` → `CANCELLED` (`200 OK` / `409`)
- `POST /api/policies/{id}/renew` — `ACTIVE` → `RENEWED` + new `BOUND` policy (`200 OK` / `409`)
- `GET /api/policies/{id}/versions` — List all `PolicyVersion` records (`200 OK`)
- `GET /api/policies/{id}/versions/as-of?date=YYYY-MM-DD` — Point-in-time version lookup (`200 OK` / `404`)
- `POST /api/policies/{id}/endorsements` — Close previous `PolicyVersion` and create new effective-dated version (`201 Created`)

---

## Rating & Underwriting Service (`:8082` · Gateway `/api/rules`)

- `POST /api/rules` — Create rule (`201 Created`)
- `GET /api/rules` — List all rules (`200 OK`)
- `GET /api/rules/{ruleId}` — Get rule (`200 OK` / `404`)
- `PUT /api/rules/{ruleId}` — Update rule (`200 OK` / `404`)
- `DELETE /api/rules/{ruleId}` — Delete rule (`204 No Content`)
- `POST /api/rules/{ruleId}/versions` — Create rule version (`201 Created`)
- `GET /api/rules/{ruleId}/versions` — List rule versions (`200 OK`)
- `GET /api/rules/versions/{versionId}` — Get rule version (`200 OK` / `404`)
- `POST /api/rules/evaluate/quote` — Evaluate active rules for a quote and persist `RuleExecution` records (`200 OK`)

---

## Claims Service (`:8083` · Gateway `/api/claims`)

- `POST /api/claims` — Submit FNOL claim (`200 OK`; validates policy ownership and claimable status via Resilience4j `PolicyClient`, returning `422` if invalid or `503` if `policy-service` is down)
- `GET /api/claims/{claimId}` — Get claim by ID (`200 OK` / `404`)

---

## Risk Service (`:8000` · Python FastAPI)

- `POST /risk-assessment` — Compute risk score for `claimId` (`200 OK`)
- `GET /risk-assessment/{claim_id}` — Get stored risk assessment (`200 OK` / `404`)
- `GET /health` — Health check (`200 OK`)
- `GET /metrics` — Prometheus metrics

---

## Audit Service (`:8084` · Gateway `/api/audit` · Stage 1 Fix Target)

- `POST /api/audit/events` — Record audit event (`200 OK`)
- `GET /api/audit/events/{eventId}` — Get audit event (`200 OK` / `404`)
- `GET /api/audit/aggregates/{aggregateType}/{aggregateId}/events` — Get aggregate timeline (`200 OK`)
- `GET /api/audit/events/type/{eventType}` — Filter by event type (`200 OK`)
- `GET /api/audit/events/correlation/{correlationId}` — Filter by correlation ID (`200 OK`)
- `POST /api/audit/processed` — Mark event ID processed (`200 OK`)
- `GET /api/audit/processed/{eventId}` — Check idempotency status (`200 OK`)

---

## SentinelOps AI Service (`:8001` · Target in Stages 3–5)

- `POST /webhook/alert` — Receives Prometheus Alertmanager notifications and launches the LangGraph triage workflow
- `POST /triage` — Manually trigger incident triage for a service / `correlationId` / time window
- `GET /incidents` & `GET /incidents/{incidentId}` — Inspect stored RCA, business impact, and verified citations
- `POST /incidents/{incidentId}/approve` — Human-in-the-Loop (HITL) approval endpoint for queued remediation actions
- `GET /health` & `GET /metrics` — Service health and AIOps telemetry (MTTI, token usage, guardrail blocks)
