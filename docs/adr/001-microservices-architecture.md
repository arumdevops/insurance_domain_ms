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
We will use a microservices architecture with focused domain services plus an API Gateway and an Agentic AIOps service:
1. API Gateway (`api-gateway`)
2. Customer Service (`customer-service`)
3. Policy Service (`policy-service`)
4. Rating Service (`rating-service`)
5. Claims Service (`claims-service`)
6. Risk/Fraud Service (`risk-service`)
7. Audit Service (`audit-service`, parked, see ADR-009)
8. SentinelOps AI Service (`sentinelops-ai`, Stages 4–6)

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
- Use Docker Compose locally (with JVM heap bounds `-Xmx384m` for the 8 GB / 4 CPU Docker limit) and a single lean EC2 instance on AWS (no EKS/Kubernetes to keep cost within ₹0–₹1,000/month)
- Implement comprehensive monitoring and observability (Prometheus, Grafana, Jaeger, Loki, OpenTelemetry)
- Use event-driven consistency and `X-Correlation-ID` propagation across HTTP and Kafka
- Implement Resilience4j timeouts, retries, and circuit breakers for synchronous calls
- Validate end-to-end flows with automated smoke and fault-injection scripts

## Related Decisions
- ADR-002: Kafka for asynchronous domain events
- ADR-003: PostgreSQL as primary database
- ADR-006: Redis for caching
- ADR-007: Synchronous REST vs asynchronous Kafka

## Date
2026-09-01