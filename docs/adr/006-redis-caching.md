# ADR-006: Redis for Caching

## Status
Accepted

## Context
We need to decide on a caching strategy to improve performance for frequently accessed, relatively static data. Options considered:
- No caching (database only)
- Caffeine/Guava cache (in-process, per-instance)
- Ehcache
- Hazelcast
- Redis (distributed cache)
- Memcached
- Caching at multiple levels (L1 local, L2 distributed)

The requirements mention using Redis selectively for rule caching, frequently accessed policy metadata, idempotency keys, and short-lived workflow state.

## Decision
We will use Redis as a distributed cache for:
1. Rule engine caching (frequently accessed rules)
2. Policy metadata lookup (customer-policy relationships, active policy checks)
3. Idempotency keys (to prevent duplicate request processing)
4. Short-lived workflow state where justified (e.g., temporary underwriting session data)
5. Rate limiting counters
6. Session storage (if needed for web frontend)

## Consequences

### Benefits
- Significant performance improvement for read-heavy operations
- Reduced database load
- Shared cache across service instances (unlike in-process caches)
- Built-in expiration and eviction policies
- Atomic operations useful for distributed algorithms (idempotency, rate limiting)
- Persistence options available if needed
- Good integration with Spring Boot via Spring Data Redis
- Pub/sub capabilities for cache invalidation
- Horizontal scalability
- Supports complex data structures (hashes, lists, sets, sorted sets)

### Drawbacks
- Additional operational complexity (managing Redis cluster)
- Potential for cache inconsistency if not managed properly
- Network latency compared to in-process cache
- Serialization/deserialization overhead
- Risk of thundering herd on cache expiry
- Cache becomes another point of failure
- Need to decide what to cache and what not to cache

## Mitigation Strategies
- Use Redis managed service (AWS ElastiCache) to reduce operational burden
- Implement proper cache invalidation strategies (time-based and event-based)
- Use cache-aside pattern with read-through where appropriate
- Implement fallback to database if Redis is unavailable
- Use appropriate cache expiration times (TTL) based on data volatility
- Monitor cache hit/miss ratios and adjust sizing accordingly
- Use Redis clustering for high availability
- Implement proper serialization (JSON or optimized binary)
- Use connection pooling (Lettuce or Jedis via Spring Data Redis)
- Implement cache warming during startup
- Use Lua scripts for atomic operations when needed

## Implementation Approach
1. Configure Spring Data Redis in each Java service that needs caching
2. Create Redis configuration class defining:
   - Connection factory (lettuce)
   - RedisTemplate for general operations
   - Specific templates for common data types (StringRedisTemplate, HashOperations)
3. Create cache service layer:
   - RuleCacheService: cache rule objects by ruleId, with version-specific caching
   - PolicyMetadataCacheService: cache active policy lookups, customer-policy mappings
   - IdempotencyCacheService: store processed request IDs with expiration
   - WorkflowStateCacheService: temporary state for multi-step operations
4. Implement cache invalidation:
   - Time-based: set appropriate TTL on cache entries
   - Event-based: listen to Kafka events for data changes and invalidate related cache
   - Manual: explicit invalidation when data updated via service layer
5. For idempotency: use Redis SET NX EX (set if not exists with expire) for atomic check-and-set
6. For rate limiting: use Redis INCR with EXPIRE or Redis cell algorithm

## Related Decisions
- ADR-001: Microservices Architecture (distributed cache works well across services)
- ADR-003: PostgreSQL as Primary Database (Redis reduces load on PostgreSQL)
- ADR-004: Effective-dated policy versioning (cache policy metadata lookups)
- ADR-002: Kafka for asynchronous domain events (use events for cache invalidation)
- ADR-007: Synchronous REST vs asynchronous Kafka (caching improves sync call performance)

## Date
2026-09-01