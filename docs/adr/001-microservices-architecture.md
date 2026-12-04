# ADR-001: Microservices Architecture

## Status
Accepted

## Context
We need to decide on the architectural style for PolicyFlow. The options considered were:
- Monolithic application
- Modular monolith
- Microservices
- Serverless/functions

The requirements specify a need to demonstrate distributed systems, cloud-native development, and independent service deployment.

## Decision
We will use a microservices architecture with approximately 5-6 services, each owning a distinct business domain:
1. Customer Service
2. Policy Service  
3. Rating & Underwriting Service
4. Claims Service
5. Risk/Fraud Service
6. Audit/Workflow Service

## Consequences

### Benefits
- Independent deployment and scaling of services
- Technology heterogeneity (Java services + Python risk service)
- Fault isolation - failure in one service doesn't necessarily bring down others
- Team autonomy - different teams can work on different services
- Ability to use different data storage technologies per service if needed
- Demonstrates distributed systems concepts required in the project

### Drawbacks
- Increased operational complexity
- Network latency between services
- Data consistency challenges (eventual consistency)
- More complex testing (integration testing across services)
- Requires investment in DevOps infrastructure
- Potential for data duplication across services

## Mitigation Strategies
- Use Kubernetes for orchestration to manage operational complexity
- Implement comprehensive monitoring and observability
- Use saga patterns or event-driven consistency where strong consistency isn't required
- Invest in contract testing and integration testing strategies
- Leverage cloud managed services where possible (managed Kafka, managed databases)
- Implement circuit breakers and bulkheads for fault tolerance

## Related Decisions
- ADR-002: Kafka for asynchronous domain events
- ADR-003: PostgreSQL as primary database
- ADR-006: Redis for caching
- ADR-007: Synchronous REST vs asynchronous Kafka

## Date
2026-09-01