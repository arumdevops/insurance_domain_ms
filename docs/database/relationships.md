# Database Relationships and Design

## Overview
PolicyFlow uses a decentralized database approach where each service owns its data. This document shows how the schemas relate to each other and the overall data flow.

## Service-to-Service Data Relationships

### Customer Service → Other Services
- **Customer Service** is the source of truth for customer, driver, and vehicle data
- **Policy Service** references customers via `customer_id` in quotes and policies
- **Claims Service** references customers via `customer_id` in claims
- **Rating Service** may reference customer data for risk factors (through context in rule execution)
- **Audit Service** stores events involving customers but doesn't reference customer table directly

### Policy Service → Other Services
- **Policy Service** is the source of truth for policies and quotes
- **Claims Service** references policies via `policy_id` in claims
- **Rating Service** evaluates policies/rules for underwriting and pricing
- **Audit Service** stores policy lifecycle events

### Claims Service → Other Services
- **Claims Service** is the source of truth for claims
- **Risk Service** processes claims for risk assessment (via Kafka events, not direct DB access)
- **Audit Service** stores claim lifecycle events

### Rating Service → Other Services
- **Rating Service** provides underwriting decisions and premium calculations
- **Policy Service** calls rating service for eligibility checks and premium calculations
- **Audit Service** stores rule execution events

### Risk Service → Other Services
- **Risk Service** provides risk assessments for claims
- **Claims Service** receives risk assessments (via direct API calls or Kafka events)
- **Audit Service** stores risk evaluation events

### Audit Service
- **Audit Service** is the source of truth for audit records
- **All services** write to audit service (via Kafka events)
- **Audit Service** does not reference other services' tables directly (maintains independence)

## Cross-Service Data Flow Patterns

### Synchronous Request/Response
1. Policy Service → Customer Service: GET /customers/{id} (validate customer exists)
2. Policy Service → Rating Service: POST /eligibility-check (get eligibility decision)
3. Policy Service → Rating Service: POST /calculate-premium (get premium amount)
4. Claims Service → Policy Service: GET /policies/{id} (verify coverage for claim)
5. Claims Service → Risk Service: POST /risk-assessment (get risk score for claim)

### Asynchronous Event-Driven (via Kafka)
1. Customer Service publishes: CustomerCreatedEvent, CustomerUpdatedEvent
2. Policy Service publishes: QuoteCreatedEvent, QuoteApprovedEvent, PolicyBoundEvent, PolicyActivatedEvent, PolicyVersionCreatedEvent
3. Claims Service publishes: ClaimCreatedEvent, ClaimSubmittedEvent, ClaimCoverageVerifiedEvent
4. Risk Service publishes: RiskEvaluatedEvent
5. All services consume relevant events for:
   - Audit record creation
   - Data synchronization (read replicas)
   - Workflow triggering
   - Cache invalidation

## Database-per-Service Benefits

### Data Ownership and Boundaries
- Each service has clear ownership of its data
- No direct database access between services (enforces API boundaries)
- Services can evolve their schema independently
- Different services can use different database technologies if needed (though we've standardized on PostgreSQL)

### Performance and Scaling
- Services can scale their databases independently based on load
- Connection pools are service-specific
- Backup and recovery can be tailored per service
- No cross-service transaction complexity

### Data Consistency Model
- **Within-service**: Strong consistency (ACID transactions)
- **Between-services**: Eventual consistency (via event-driven architecture)
- **Conflict resolution**: Services designed to handle temporary inconsistencies
- **Audit trail**: Complete history of all changes stored in Audit Service

## Example Data Flows

### Quote Creation Flow
1. Customer Service: Customer record created (postgres)
2. Policy Service: Quote created (postgres) + QuoteCreatedEvent (kafka)
3. Rating Service: Consumes QuoteCreatedEvent, evaluates eligibility, returns decision
4. Policy Service: Updates quote status based on rating service response
5. Audit Service: Consumes relevant events, creates audit records

### Claim Submission Flow
1. Claims Service: Claim created (postgres) + ClaimCreatedEvent (kafka)
2. Claims Service: Calls Policy Service to validate coverage (sync)
3. Claims Service: Publishes ClaimCoverageVerifiedEvent (kafka)
4. Risk Service: Consumes ClaimCreatedEvent, performs risk assessment
5. Risk Service: Publishes RiskEvaluatedEvent (kafka)
6. Claims Service: Consumes RiskEvaluatedEvent, updates claim with risk score
7. Audit Service: Consumes all events, creates comprehensive audit trail

## Schema Evolution Strategies

### Backward Compatibility
- All schema changes must be backward compatible where possible
- Use additive changes (new columns/tables) rather than breaking changes
- When breaking changes are necessary, use versioned APIs and dual-write periods

### Migration Management
- Each service manages its own Flyway migrations
- Migrations are tested in isolation
- Deployment processes include migration steps
- Rollback procedures documented for critical changes

## Monitoring and Maintenance
- Each service monitors its own database performance
- Connection pool metrics exposed via Actuator
- Slow query logging enabled in development
- Regular index usage review
- Archive strategies for historical data (especially audit events)

This decentralized approach aligns with microservices principles while maintaining data integrity and providing comprehensive audit capabilities through the dedicated Audit Service.