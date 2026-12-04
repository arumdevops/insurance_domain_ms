# ADR-007: Synchronous REST vs Asynchronous Kafka Communication

## Status
Accepted

## Context
We need to decide when to use synchronous REST calls versus asynchronous Kafka events for communication between services. Options considered:
- Synchronous REST for all inter-service communication
- Asynchronous messaging (Kafka) for all inter-service communication
- Hybrid approach: Synchronous for request/response, asynchronous for events/notifications
- gRPC for synchronous communication
- GraphQL for data fetching
- Webhooks/Hooks

## Decision
We will use a hybrid approach:
- **Synchronous REST/HTTP** for request-response interactions where the caller needs an immediate result to proceed
- **Asynchronous Kafka events** for notifications of facts that have happened (domain events) where immediate response is not required

## Consequences

### Benefits
- Appropriate coupling: synchronous for tight request/response flows, asynchronous for loose event-driven interactions
- Better user experience: critical paths (quote creation, claim submission) remain responsive
- Improved system throughput: asynchronous processing decouples services and allows buffering
- Enhanced fault tolerance: asynchronous messaging provides resilience through retries and dead letter queues
- Clear separation of concerns: commands (synchronous) vs events (asynchronous)
- Supports both traditional CRUD workflows and event-driven architectures
- Enables scalability: event consumers can be scaled independently
- Provides audit trail: all significant business actions produce events
- Enables loose coupling and independent deployment

### Drawbacks
- Increased complexity in deciding which pattern to use
- Potential for inconsistency between synchronous views and asynchronous event processing
- Need to handle eventual consistency in asynchronous flows
- More complex failure handling (need to consider both sync and async failure modes)
- Requires understanding of both paradigms by development team
- Risk of overusing synchronous calls and creating tight coupling
- Risk of overusing asynchronous and losing transactional consistency where needed

## Mitigation Strategies
- Establish clear guidelines for when to use each pattern
- Implement idempotency for both synchronous requests and asynchronous event processing
- Use saga patterns or event-driven consistency for cross-service transactions that require consistency
- Implement correlation ID tracking to trace requests across synchronous and asynchronous boundaries
- Design services to be resilient to temporary inconsistency
- Use read-model projections for eventually consistent views when needed
- Implement circuit breakers for synchronous calls to prevent cascade failures
- Use timeout and retry policies appropriately for both patterns
- Provide clear documentation and examples

## Implementation Guidelines

### Use Synchronous REST When:
1. **Request/Response Required**: Caller needs data or confirmation to proceed with user interaction
   - Quote creation: need premium amount to show user
   - Policy lookup: need current policy details for display
   - Validation: need to check if something exists/is valid
   - Command execution with immediate feedback: bind policy, submit claim (initial validation)
2. **Transactional Consistency Needed**: Operation spans multiple services and requires ACID properties (though we'll minimize these)
   - Note: We will avoid distributed transactions; instead use eventual consistency where possible
3. **Low Latency Critical**: User-facing operations where delay impacts experience
4. **Simple CRUD Operations**: Standard create/read/update/delete where immediate confirmation is expected

### Use Asynchronous Kafka Events When:
1. **Notification/Fact Reporting**: Something has happened that other services might care about
   - Policy created, updated, cancelled
   - Claim submitted, approved, settled
   - Customer information changed
   - Rule created/updated/deactivated
2. **Decoupled Processing**: Downstream processing doesn't need to block the original request
   - Risk evaluation after claim submission
   - Audit record creation
   - Notification sending (email/SMS)
   - External system integration
   - Data replication/search index updates
3. **Event-Driven Workflows**: Business processes triggered by events
   - Policy activation after binding and payment
   - Renewal process initiation before expiration
   - Fraud monitoring based on claim patterns
4. **High Volume/Latency Tolerant**: Operations that can handle some delay
5. **Audit/Compliance**: Immutable record of business facts

### Specific Examples in PolicyFlow:
**Synchronous:**
- POST /quotes (returns quote with premium)
- POST /quotes/{quoteId}/bind (returns bound policy)
- POST /claims (returns claim ID after initial validation)
- GET /policies/{policyId}/versions (returns version history)
- POST /eligibility-check (returns eligibility result)

**Asynchronous (Events Published):**
- QuoteCreatedEvent (after quote saved)
- QuoteApprovedEvent (after underwriting approval)
- PolicyBoundEvent (after premium payment)
- PolicyActivatedEvent (after activation request)
- ClaimCreatedEvent (after FNOL submission)
- ClaimCoverageVerifiedEvent (after coverage check)
- RiskEvaluatedEvent (after risk service processes claim)
- PolicyVersionCreatedEvent (after endorsement)

## Related Decisions
- ADR-001: Microservices Architecture
- ADR-002: Kafka for asynchronous domain events
- ADR-003: PostgreSQL as Primary Database (synchronous reads)
- ADR-004: Effective-dated policy versioning (affects what data is returned synchronously)
- ADR-005: Optimistic locking (relevant for synchronous update conflicts)
- ADR-006: Redis for caching (improves synchronous call performance)

## Date
2026-09-01