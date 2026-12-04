# Repository Structure

```
policyflow/
├── services/
│   ├── customer-service/
│   │   ├── src/
│   │   │   ├── main/
│   │   │   │   ├── java/
│   │   │   │   │   └── com/
│   │   │   │   │       └── policyflow/
│   │   │   │   │           └── customerservice/
│   │   │   │   │               ├── domain/
│   │   │   │   │               │   ├── model/
│   │   │   │   │               │   │   ├── Customer.java
│   │   │   │   │               │   │   ├── Driver.java
│   │   │   │   │               │   │   └── Vehicle.java
│   │   │   │   │               │   ├── repository/
│   │   │   │   │               │   │   ├── CustomerRepository.java
│   │   │   │   │               │   │   ├── DriverRepository.java
│   │   │   │   │               │   │   └── VehicleRepository.java
│   │   │   │   │               │   └── event/
│   │   │   │   │               │       ├── CustomerCreatedEvent.java
│   │   │   │   │               │       └── CustomerUpdatedEvent.java
│   │   │   │   │               ├── application/
│   │   │   │   │               │   ├── service/
│   │   │   │   │               │   │   ├── CustomerService.java
│   │   │   │   │               │   │   ├── DriverService.java
│   │   │   │   │               │   │   └── VehicleService.java
│   │   │   │   │               │   ├── dto/
│   │   │   │   │               │   │   ├── CustomerDto.java
│   │   │   │   │               │   │   ├── DriverDto.java
│   │   │   │   │               │   │   └── VehicleDto.java
│   │   │   │   │               │   └── usecase/
│   │   │   │   │               │       ├── CreateCustomerUseCase.java
│   │   │   │   │               │       └── UpdateCustomerUseCase.java
│   │   │   │   │               ├── infrastructure/
│   │   │   │   │               │   ├── config/
│   │   │   │   │               │   │   ├── DatabaseConfig.java
│   │   │   │   │               │   ├── kafka/
│   │   │   │   │               │   │   ├── CustomerEventPublisher.java
│   │   │   │   │               │   │   └── CustomerEventConsumer.java
│   │   │   │   │               │   └── web/
│   │   │   │   │               │       ├── controller/
│   │   │   │   │               │       │   ├── CustomerController.java
│   │   │   │   │               │       │   ├── DriverController.java
│   │   │   │   │               │       │   └── VehicleController.java
│   │   │   │   │               │       └── config/
│   │   │   │   │               │           ├── SecurityConfig.java
│   │   │   │   │               │           └── WebConfig.java
│   │   │   │   │               └── exception/
│   │   │   │   │                   ├── CustomerNotFoundException.java
│   │   │   │   │                   └── GlobalExceptionHandler.java
│   │   │   │   └── resources/
│   │   │   │       ├── application.yml
│   │   │   │       ├── db/
│   │   │   │       │   └── migration/
│   │   │   │       │       ├── V1__init_customer_schema.sql
│   │   │   │       │       └── V2__add_indexes.sql
│   │   │   │       └── logback-spring.xml
│   │   │   └── test/
│   │   │       ├── java/
│   │   │       │   └── com/
│   │   │       │       └── policyflow/
│   │   │       │           └── customerservice/
│   │   │       │               ├── domain/
│   │   │       │               │   └── ... (unit tests)
│   │   │       │               ├── application/
│   │   │       │               │   └── ... (service tests)
│   │   │       │               └── infrastructure/
│   │   │       │                   └── ... (integration tests)
│   │   │       └── resources/
│   │   │           └── application-test.yml
│   │   ├── pom.xml
│   │   └── Dockerfile
│   ├── policy-service/
│   │   ├── src/
│   │   │   └── ... (similar structure)
│   │   ├── pom.xml
│   │   └── Dockerfile
│   ├── rating-service/
│   │   ├── src/
│   │   │   └── ... (similar structure + rule engine)
│   │   ├── pom.xml
│   │   └── Dockerfile
│   ├── claims-service/
│   │   ├── src/
│   │   │   └── ... (similar structure)
│   │   ├── pom.xml
│   │   └── Dockerfile
│   ├── audit-service/
│   │   ├── src/
│   │   │   └── ... (similar structure)
│   │   ├── pom.xml
│   │   └── Dockerfile
│   └── risk-service/
│       ├── src/
│       │   ├── main/
│       │   │   └── python/
│       │   │       ├── app/
│       │   │       │   ├── api/
│       │   │       │   │   ├── routes.py
│       │   │       │   │   └── models.py
│       │   │       │   ├── core/
│       │   │       │   │   ├── config.py
│       │   │       │   │   └── ml_model.py
│       │   │       │   └── utils/
│       │   │       │       └── helpers.py
│       │   │       └── Dockerfile
│       │   └── test/
 │       │       └── ... (python tests)
│       ├── requirements.txt
│       └── Dockerfile
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   ├── pages/
│   │   ├── services/
│   │   ├── hooks/
│   │   ├── utils/
│   │   ├── styles/
│   │   └── context/
│   ├── package.json
│   ├── next.config.js
│   ├── tailwind.config.js
│   └── Dockerfile
├── infrastructure/
│   ├── docker/
│   │   ├── docker-compose.yml
│   │   └── Dockerfiles/
│   ├── kubernetes/
│   │   ├── bases/
│   │   │   ├── customer-service/
│   │   │   ├── policy-service/
│   │   │   ├── rating-service/
│   │   │   ├── claims-service/
│   │   │   ├── audit-service/
│   │   │   └── risk-service/
│   │   └── overlays/
│   │       ├── development/
│   │       └── production/
│   ├── helm/
│   │   └── policyflow/
│   │       ├── Chart.yaml
│   │       ├── values.yaml
│   │       ├── templates/
│   │       │   ├── deployments/
│   │       │   ├── services/
│   │       │   ├── ingresses/
│   │       │   └── configmaps/
│   │       └── charts/
│   └── terraform/
│       ├── main.tf
│       ├── variables.tf
│       ├── outputs.tf
│       └── modules/
│           ├── eks/
│           ├── rds/
│           ├── redis/
│           └── s3/
├── docs/
│   ├── architecture/
│   ├── api/
│   ├── adr/
│   ├── database/
│   └── events/
├── load-tests/
│   ├── scripts/
│   └── results/
├── .github/
│   └── workflows/
│       ├── ci.yml
│       ├── cd.yml
│       └── security.yml
├── docker-compose.yml
├── README.md
└── LICENSE
```

## Service Internal Structure

Each Java service follows a hexagonal/clean architecture approach:

1. **domain/** - Core business logic and entities
   - model/ - JPA entities and domain objects
   - repository/ - Spring Data JPA repositories
   - event/ - Domain events published to Kafka

2. **application/** - Application services and use cases
   - service/ - Business logic services
   - dto/ - Data Transfer Objects for API
   - usecase/ - Specific business operations

3. **infrastructure/** - Technical concerns
   - config/ - Spring configuration classes
   - kafka/ - Kafka producers and consumers
   - web/ - REST controllers and web configuration
   - exception/ - Custom exceptions and handlers

4. **resources/** - Configuration files
   - application.yml - Spring Boot configuration
   - db/migration/ - Flyway SQL migrations
   - logback-spring.xml - Logging configuration

## Technology-Specific Structures

### Risk Service (Python)
- app/api/ - FastAPI routes and models
- app/core/ - Core business logic and ML model
- app/utils/ - Utility functions
- requirements.txt - Python dependencies

### Frontend
- components/ - Reusable React components
- pages/ - Next.js pages (routes)
- services/ - API service clients
- hooks/ - Custom React hooks
- utils/ - Utility functions
- styles/ - CSS and Tailwind configuration
- context/ - React context providers

## Build Artifacts

Each service produces:
- Docker image (published to ECR)
- Kubernetes manifests (via Helm chart)
- JAR file (for Java services) or Python package

## Dependency Management

- Java services use Maven (pom.xml)
- Python service uses pip (requirements.txt)
- Frontend uses npm/yarn (package.json)

## Configuration

- Environment-specific configuration via application-{profile}.yml
- Kubernetes ConfigMaps and Secrets for deployment
- Terraform variables for infrastructure