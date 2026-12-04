# API Specification Overview

This document provides an overview of the REST APIs exposed by each service in the PolicyFlow platform.

## Base Path
All APIs follow the base path: `/api/v1/{service-name}/`

## Common Response Formats

### Success Response
```json
{
  "data": {...},
  "timestamp": "2026-09-01T10:30:00Z",
  "correlationId": "corr-123456789"
}
```

### Error Response
```json
{
  "timestamp": "2026-09-01T10:30:00Z",
  "status": 400,
  "error": "VALIDATION_ERROR",
  "message": "Invalid request data",
  "path": "/api/v1/customers",
  "correlationId": "corr-123456789"
}
```

## Customer Service

### Customer Management
- `POST /api/v1/customers` - Create a new customer
- `GET /api/v1/customers/{customerId}` - Get customer by ID
- `PUT /api/v1/customers/{customerId}` - Update customer
- `GET /api/v1/customers/{customerId}/vehicles` - Get customer's vehicles
- `GET /api/v1/customers/{customerId}/policies` - Get customer's policies
- `GET /api/v1/customers` - List customers (with pagination)

### Driver Management
- `POST /api/v1/customers/{customerId}/drivers` - Add driver to customer
- `GET /api/v1/customers/{customerId}/drivers/{driverId}` - Get driver
- `PUT /api/v1/customers/{customerId}/drivers/{driverId}` - Update driver
- `DELETE /api/v1/customers/{customerId}/drivers/{driverId}` - Remove driver

### Vehicle Management
- `POST /api/v1/customers/{customerId}/vehicles` - Add vehicle to customer
- `GET /api/v1/customers/{customerId}/vehicles/{vehicleId}` - Get vehicle
- `PUT /api/v1/customers/{customerId}/vehicles/{vehicleId}` - Update vehicle
- `DELETE /api/v1/customers/{customerId}/vehicles/{vehicleId}` - Remove vehicle

## Policy Service

### Quote Management
- `POST /api/v1/quotes` - Create a new quote
- `GET /api/v1/quotes/{quoteId}` - Get quote by ID
- `POST /api/v1/quotes/{quoteId}/bind` - Bind quote to create policy
- `POST /api/v1/quotes/{quoteId}/cancel` - Cancel quote

### Policy Management
- `GET /api/v1/policies/{policyId}` - Get policy by ID
- `GET /api/v1/policies` - List policies (with filtering)
- `POST /api/v1/policies/{policyId}/activate` - Activate bound policy
- `POST /api/v1/policies/{policyId}/cancel` - Cancel policy
- `POST /api/v1/policies/{policyId}/renew` - Renew policy
- `GET /api/v1/policies/{policyId}/versions` - Get policy version history
- `GET /api/v1/policies/{policyId}/versions/{versionNumber}` - Get specific policy version
- `POST /api/v1/policies/{policyId}/endorsements` - Create endorsement

## Rating & Underwriting Service

### Eligibility & Underwriting
- `POST /api/v1/eligibility-check` - Check eligibility for quote
- `POST /api/v1/underwriting-decision` - Make underwriting decision
- `POST /api/v1/calculate-premium` - Calculate premium for quote/policy

### Rule Management
- `GET /api/v1/rules` - List all rules
- `POST /api/v1/rules` - Create new rule
- `GET /api/v1/rules/{ruleId}` - Get rule by ID
- `PUT /api/v1/rules/{ruleId}` - Update rule
- `POST /api/v1/rules/{ruleId}/versions` - Create new rule version
- `GET /api/v1/rules/{ruleId}/versions/{versionNumber}` - Get specific rule version
- `PUT /api/v1/rules/{ruleId}/activate` - Activate rule
- `PUT /api/v1/rules/{ruleId}/deactivate` - Deactivate rule

## Claims Service

### Claim Management
- `POST /api/v1/claims` - Submit new claim (FNOL)
- `GET /api/v1/claims/{claimId}` - Get claim by ID
- `GET /api/v1/claims` - List claims (with filtering)
- `POST /api/v1/claims/{claimId}/submit` - Submit claim for processing
- `POST /api/v1/claims/{claimId}/approve` - Approve claim
- `POST /api/v1/claims/{claimId}/reject` - Reject claim
- `POST /api/v1/claims/{claimId}/settle` - Settle claim
- `GET /api/v1/claims/{claimId}/timeline` - Get claim processing timeline

### Coverage Verification
- `POST /api/v1/claims/{claimId}/verify-coverage` - Verify coverage for claim

## Risk/Fraud Service

### Risk Assessment
- `POST /api/v1/risk-assessment` - Perform risk assessment on claim
- `GET /api/v1/risk-assessment/{claimId}` - Get risk assessment for claim
- `POST /api/v1/risk-assessment/{claimId}/reevaluate` - Re-evaluate risk

## Audit Service

### Audit Queries
- `GET /api/v1/audit/events` - Query audit events (with filtering)
- `GET /api/v1/audit/entities/{entityType}/{entityId}/timeline` - Get timeline for entity
- `GET /api/v1/audit/entities/{entityType}/{entityId}/versions` - Get versions of entity

## Common Parameters

### Pagination
- `page`: Page number (default: 0)
- `size`: Page size (default: 20)
- `sort`: Sort field (default: createdAt,desc)

### Filtering
Most list endpoints support filtering via query parameters:
- `createdAfter`: ISO date timestamp
- `createdBefore`: ISO date timestamp
- `status`: Status enum value
- `customerId`: Filter by customer ID

## Idempotency
POST endpoints support idempotency via the `Idempotency-Key` header:
```
Idempotency-Key: <unique-uuid>
```

## Authentication
All endpoints require JWT authentication via Authorization header:
```
Authorization: Bearer <jwt-token>
```

Roles and permissions:
- CUSTOMER: Access own resources
- UNDERWRITER: Access underwriting and rule management
- CLAIMS_ADJUSTER: Access claim processing
- ADMIN: Full access