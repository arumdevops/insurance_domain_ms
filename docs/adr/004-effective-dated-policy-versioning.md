# ADR-004: Effective-Dated Policy Versioning

## Status
Accepted

## Context
We need to decide how to handle policy changes over time, particularly endorsements and renewals. The requirements specify that we must not overwrite historical policy data and must be able to reconstruct the policy as it existed at any point in time for claims processing.

Options considered:
- Overwrite current record with new values (no history)
- Save copies of entire policy record on change (simple versioning)
- Effective-dated tables (temporal tables)
- Event sourcing with snapshot
- Separate history table approach
- Database-native temporal tables (PostgreSQL 10+)

## Decision
We will implement effective-dated policy versioning using application-managed temporal tables with explicit effectiveFrom and effectiveTo dates on PolicyVersion entities.

## Consequences

### Benefits
- Ability to reconstruct historical policy state for any point in time
- Essential for accurate claims processing (what coverage was in effect on incident date?)
- Clear audit trail of all changes
- Supports business rules about when changes can be made
- Enables renewal processing by copying current version as base
- No overwriting of historical data
- Works well with optimistic locking
- Compatible with standard SQL queries for historical lookups
- Demonstrates understanding of temporal data patterns important in insurance

### Drawbacks
- Increased storage requirements (multiple versions)
- More complex queries (need to filter by effective date)
- Application logic required to maintain effective date integrity
- Risk of gaps or overlaps in effective dates if not managed properly
- More complex data model

## Mitigation Strategies
- Implement service layer methods that enforce effective date continuity (no gaps/overlaps)
- Use database constraints where possible (check constraints for effectiveFrom < effectiveTo)
- Create indexes on effectiveFrom/effectiveTo for query performance
- Implement validation in service layer to prevent invalid effective dates
- Use database views for current-version-only queries to simplify application code
- Provide utility methods for common temporal queries (asOfDate, betweenDates)
- Thoroughly test edge cases (same-day endorsements, back-dated changes, etc.)

## Implementation Approach
1. Policy entity represents the logical policy (one per customer)
2. PolicyVersion entity represents a specific version with:
   - versionNumber (incremental)
   - effectiveFrom (inclusive)
   - effectiveTo (exclusive, null for current)
   - status (BOUND, ACTIVE, etc.)
   - premiumAmount
   - references to Customer
3. When an endorsement is made:
   - Current version's effectiveTo is set to endorsement effective date - 1 day
   - New version created with effectiveFrom = endorsement effective date
   - effectiveTo = null (until next change)
   - versionNumber incremented
4. For claims processing:
   - Find PolicyVersion where incidentDate BETWEEN effectiveFrom AND effectiveTo (or effectiveTo IS NULL for current)
5. Indexes will be created on (policyId, effectiveFrom, effectiveTo) for efficient lookups

## Related Decisions
- ADR-001: Microservices Architecture
- ADR-003: PostgreSQL as Primary Database (supports temporal queries well)
- ADR-005: Optimistic locking (will use @Version on PolicyVersion)
- ADR-002: Kafka for asynchronous domain events (will publish PolicyVersionCreatedEvent)

## Date
2026-09-01