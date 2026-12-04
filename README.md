# PolicyFlow: Enterprise Property & Casualty Insurance Core Platform

PolicyFlow is a simplified enterprise P&C insurance core platform that supports the lifecycle of a personal auto insurance policy. It demonstrates production-grade enterprise Java/Spring Boot engineering, distributed systems, event-driven architecture, business-rule modeling, cloud-native development, reliability engineering, testing, observability, and insurance-domain understanding.

## Table of Contents
- [Architecture](#architecture)
- [Technology Stack](#technology-stack)
- [Service Responsibilities](#service-responsibilities)
- [Domain Model](#domain-model)
- [Policy Lifecycle](#policy-lifecycle)
- [Rules Engine](#rules-engine)
- [Event-Driven Architecture](#event-driven-architecture)
- [Reliability Mechanisms](#reliability-mechanisms)
- [Security](#security)
- [Observability](#observability)
- [Testing](#testing)
- [CI/CD](#cicd)
- [AWS Architecture](#aws-architecture)
- [Local Setup](#local-setup)
- [API Documentation](#api-documentation)
- [Performance Testing](#performance-testing)
- [Failure Testing](#failure-testing)
- [Architecture Decisions](#architecture-decisions)
- [Future Improvements](#future-improvements)

## Architecture
PolicyFlow follows a microservices architecture with domain-driven design principles. The system consists of approximately 5-6 services:

1. **Customer Service**: Manages customer, driver, and vehicle data.
2. **Policy Service**: Handles quote and policy lifecycle, including effective-dated versioning.
3. **Rating + Underwriting Service**: Implements a configurable business rules engine for eligibility, underwriting decisions, and premium calculation.
4. **Claims Service**: Supports First Notice of Loss (FNOL) and claim workflow.
5. **Risk/Fraud Service**: Python-based service that provides risk scoring for claims using machine learning.
6. **Audit/Workflow Service**: Consumes domain events to maintain immutable audit records and track workflow execution.

The services communicate via synchronous REST APIs and asynchronous domain events through Apache Kafka.

For detailed architecture diagrams and decisions, see the [architecture documentation](./docs/architecture).

## Technology Stack
- **Backend**: Java 21, Spring Boot 3.x, Spring Web, Spring Data JPA, Spring Security, Spring Validation, Spring Kafka, Spring Actuator, Resilience4j, Lombok, MapStruct
- **Database**: PostgreSQL
- **Caching**: Redis
- **Messaging**: Apache Kafka
- **Risk Service**: Python 3.12+, FastAPI, scikit-learn
- **Frontend**: Next.js, React, TypeScript, Tailwind CSS, React Query/TanStack Query
- **Infrastructure**: Docker, Docker Compose, Kubernetes, Helm, Terraform, AWS
- **AWS**: EKS, RDS PostgreSQL, ElastiCache/Redis, S3, ECR, IAM, CloudWatch
- **CI/CD**: GitHub Actions
- **Observability**: Prometheus, Grafana, Micrometer, Spring Boot Actuator, Structured JSON logging, Correlation IDs
- **Testing**: JUnit 5, Mockito, Spring Boot Test, Testcontainers, REST Assured
- **API Documentation**: OpenAPI 3, Swagger UI
- **Code Quality**: Checkstyle/Spotless, SonarQube, OWASP dependency scanning

For more details, refer to the [technology stack section](#technology-stack) in the requirements.

## Service Responsibilities
See the [service responsibilities](./docs/architecture/service-responsibilities.md) for detailed breakdown.

## Domain Model
See the [domain model](./docs/architecture/domain-model.md) for entity relationships and attributes.

## Policy Lifecycle
The policy lifecycle includes states: QUOTED, UNDERWRITING, APPROVED, REJECTED, BOUND, ACTIVE, SUSPENDED, CANCELLED, EXPIRED, RENEWED. Transitions are managed via an explicit state machine.

See the [policy lifecycle diagram](./docs/architecture/policy-lifecycle.md).

## Rules Engine
The rating service implements a configurable business rules engine using a database-backed structured rule representation. Rules support priority, versioning, effective dates, and audit trails.

See the [rules engine documentation](./docs/architecture/rules-engine.md).

## Event-Driven Architecture
Domain events are published to Kafka topics and consumed by interested services. Key topics include policy.events, claim.events, customer.events, risk.events, and audit.events.

See the [event model](./docs/events) and [Kafka flow](./docs/architecture/kafka-event-flow.md).

## Reliability Mechanisms
The platform implements idempotency, retry with exponential backoff, dead letter queues, circuit breakers, timeouts, graceful degradation, health checks, optimistic concurrency, and structured error responses.

See the [reliability section](#reliability-mechanisms) and related documentation.

## Security
Authentication is handled via JWT with role-based access control (RBAC) for roles: CUSTOMER, UNDERWRITER, CLAIMS_ADJUSTER, ADMIN. Passwords are never stored in plaintext.

## Observability
Each service exposes Actuator endpoints (/actuator/health, /actuator/info, /actuator/prometheus) and implements structured logging with correlation IDs. Metrics cover request latency, error rates, Kafka consumer lag, and business metrics.

See the [observability documentation](./docs/architecture/observability.md).

## Testing
Unit tests cover domain logic, rule engine, and state machines. Integration tests use Testcontainers for PostgreSQL, Kafka, and Redis. REST API and Kafka consumer tests are also included.

See the [testing strategy](#testing) and [load testing](#performance-testing).

## CI/CD
GitHub Actions pipelines compile, run static analysis, execute unit and integration tests, build Docker images, scan for vulnerabilities, push images, and deploy to Kubernetes environments.

See the [CI/CD workflows](./.github/workflows).

## AWS Architecture
Terraform provisions AWS resources including EKS cluster, RDS PostgreSQL, ElastiCache Redis, S3 buckets, ECR repositories, and IAM roles. Services are deployed to EKS via Helm charts.

See the [infrastructure documentation](./infrastructure/terraform).

## Local Setup
For local development, docker-compose orchestrates all services, including PostgreSQL, Redis, Kafka, and the frontend.

See the [docker-compose.yml](./docker-compose.yml) and instructions in the [local setup guide](./docs/local-setup.md).

## API Documentation
REST APIs are documented with OpenAPI 3 specifications. Swagger UI is available at /swagger-ui.html in each service.

See the [API documentation](./docs/api).

## Performance Testing
Load testing is performed using k6 or Gatling to benchmark quote creation, premium calculation, policy lookup, claim creation, and Kafka event processing.

See the [load tests](./load-tests) and results.

## Failure Testing
The platform includes failure scenario tests for duplicate requests, service unavailability, timeouts, concurrent updates, and invalid transitions.

See the [failure testing documentation](./docs/failure-testing.md).

## Architecture Decisions
Important architectural decisions are documented as Architecture Decision Records (ADRs) in [docs/adr](./docs/adr).

## Future Improvements
Potential enhancements include advanced machine learning models for risk scoring, additional policy types (homeowners, commercial), enhanced fraud detection, and更多的保单批注类型.

---
*PolicyFlow is designed to demonstrate enterprise-grade software engineering practices in the context of a P&C insurance platform.*