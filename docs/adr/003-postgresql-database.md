# ADR-003: PostgreSQL as Primary Database

## Status
Accepted

## Context
We need to choose a primary relational database for storing business data in each service. Options considered:
- PostgreSQL
- MySQL/MariaDB
- Oracle Database
- Microsoft SQL Server
- Amazon Aurora (PostgreSQL/MySQL compatible)
- NoSQL databases (MongoDB, Cassandra)

The requirements emphasize data integrity, ACID transactions, and the need for complex queries and reporting capabilities.

## Decision
We will use PostgreSQL as the primary relational database for all Java-based services in PolicyFlow.

## Consequences

### Benefits
- Strong ACID compliance for transactional integrity
- Advanced features: JSONB, full-text search, GIS support, window functions
- Excellent performance and scalability
- Open source with strong community support
- Rich ecosystem of tools and extensions (PostGIS, TimescaleDB, pg_partman)
- Well-suited for the relational nature of insurance data (customers, policies, claims)
- Supports optimistic locking through native version fields
- Good integration with Spring Data JPA and Hibernate
- Runs cleanly in a single containerized PostgreSQL instance with isolated databases (`customerservice`, `policyservice`, `ratingservice`, `claimsservice`, `auditservice`, `sentinelops`)

### Drawbacks
- Vertical scaling limits compared to some NoSQL solutions
- May require more careful schema design than document databases
- Replication lag can affect read-after-write consistency in distributed setups
- Memory usage can be high for large datasets

## Mitigation Strategies
- Use connection pooling (HikariCP) to manage database connections efficiently
- Implement read replicas for read-heavy workloads
- Use partitioning for large tables (claims, audit events) when needed
- Implement proper indexing strategies based on query patterns
- Use connection timeout and retry mechanisms
- Consider CQRS architecture for read-heavy operations if needed
- Run a single PostgreSQL container with `postgres-exporter` monitoring connection pools rather than provisioning expensive AWS RDS instances within the ₹0–₹1,000/month budget

## Related Decisions
- ADR-001: Microservices Architecture (each service owns its database)
- ADR-006: Redis for caching (complementary to PostgreSQL)
- ADR-004: Effective-dated policy versioning (requires temporal queries well-supported by PostgreSQL)
- ADR-005: Optimistic locking (PostgreSQL handles this natively)

## Date
2026-09-01