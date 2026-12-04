# ADR-002: Use Kafka for Asynchronous Domain Events

## Status
Accepted

## Context
We need to decide how to handle communication between services, particularly for:
- Notifying other services of important business events (policy created, claim submitted, etc.)
- Maintaining loose coupling between services
- Ensuring reliable event delivery
- Supporting event-driven architectures and audit trails

Options considered:
- Direct REST calls for all inter-service communication
- Message queues (RabbitMQ, ActiveMQ)
- Apache Kafka
- gRPC streaming
- Webhooks

## Decision
We will use Apache Kafka as the event streaming platform for publishing and consuming domain events between services.

## Consequences

### Benefits
- High throughput and scalability for event processing
- Durability and fault tolerance through replication
- Ability to replay events for audit trails, debugging, and rebuilding read models
- Multiple consumer groups can process the same events for different purposes
- Schema evolution support with schema registry
- Excellent fit for event sourcing and CQRS patterns
- Strong ecosystem and tooling (Kafka Streams, ksqlDB, Confluent Platform)
- Enables true event-driven architecture where services react to events

### Drawbacks
- Increased operational complexity (managing Kafka cluster, Zookeeper)
- Eventually consistency model may require adjustment for developers familiar with ACID transactions
- Potential for event ordering complexities
- Requires handling of duplicate events (idempotency)
- Learning curve for teams unfamiliar with Kafka concepts

## Mitigation Strategies
- Use managed Kafka service (Confluent Cloud, AWS MSK) in production to reduce operational burden
- Implement idempotent event consumers using event deduplication
- Use schema registry (Confluent Schema Registry or AWS Glue) for schema management
- Provide clear documentation and training on Kafka concepts
- Implement dead letter queues for poison pill events
- Use Kafka monitoring tools (Confluent Control Plane, Burrow, LinkedIn Burrow)
- Start with simple event publishing/consuming before advancing to stream processing

## Implementation Approach
- Each service will publish domain events to Kafka topics named after the service (e.g., policy.events, claim.events)
- Services will consume relevant events using consumer groups
- Events will be published after local transaction commits to ensure consistency
- Key design principles:
  - Events represent facts that have happened (past tense naming)
  - Events contain sufficient information for consumers to act without needing to call back
  - Events are versioned to allow evolution
  - Services are responsible for their own data consistency
  - Event schemas will be well-documented and maintained

## Related Decisions
- ADR-001: Microservices Architecture
- ADR-004: Effective-dated policy versioning
- ADR-005: Optimistic locking
- ADR-007: Synchronous REST vs asynchronous Kafka

## Date
2026-09-01