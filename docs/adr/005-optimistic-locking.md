# ADR-005: Optimistic Locking for Concurrent Updates

## Status
Accepted

## Context
We need to handle concurrent updates to the same entity (e.g., two underwriters modifying the same rule, two adjusters updating the same claim) without losing updates or causing inconsistent states. Options considered:
- Pessimistic locking (select for update)
- Last-write-wins (overwrite without checking)
- Optimistic locking with version numbers
- Application-level locking (in-memory or distributed)
- Immutable eventsourcing approach

## Decision
We will use optimistic locking with version numbers (@Version in JPA) for entities that can be modified concurrently, particularly:
- PolicyVersion
- Claim
- Rule
- Customer (for profile updates)

## Consequences

### Benefits
- Prevents lost updates in concurrent scenarios
- Better performance than pessimistic locking (no locks held during transaction)
- Deadlock-free
- Works well with Spring Data JPA and Hibernate
- Provides clear failure detection (OptimisticLockException)
- Scales well under moderate contention
- Standard approach that developers understand
- Complements our effective-dated versioning approach

### Drawbacks
- Requires retry logic in application for transient conflicts
- Doesn't prevent all types of conflicts (only update-update conflicts)
- May cause user frustration if frequent conflicts require retry
- Version numbers increase storage slightly
- Not suitable for high-contention scenarios

## Mitigation Strategies
- Implement retry mechanisms with exponential backoff for business operations likely to have conflicts
- Provide clear error messages to users when conflicts occur ("This record was modified by another user. Please reload and try again.")
- Lock only specific fields when possible (though optimistic locking typically locks the whole row)
- Consider separating frequently updated fields into different entities if needed
- Use proper transaction boundaries (keep transactions short)
- Monitor conflict rates and adjust retry strategies accordingly
- For very high contention scenarios, consider alternative approaches

## Implementation Approach
1. Add @Version field to entities requiring optimistic locking:
   ```java
   @Version
   private Integer version;
   ```
2. Spring Data JPA will automatically include version in WHERE clauses for updates
3. When concurrent update occurs:
   - First transaction commits successfully
   - Second transaction's update will affect 0 rows (version mismatch)
   - Hibernate throws OptimisticLockException
4. Service layer will catch OptimisticLockException and:
   - Log the conflict for monitoring
   - Optionally retry the operation (with fresh data)
   - Throw domain-specific exception to presentation layer
5. Presentation layer will show user-friendly error and offer to retry
6. For critical operations, implement explicit retry logic with backoff

## Related Decisions
- ADR-001: Microservices Architecture
- ADR-003: PostgreSQL as Primary Database (supports row-level locking when needed)
- ADR-004: Effective-dated policy versioning (PolicyVersion entities will use optimistic locking)
- ADR-006: Redis for caching (cache invalidation needed on updates)

## Date
2026-09-01