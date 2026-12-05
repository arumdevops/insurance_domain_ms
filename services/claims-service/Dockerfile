# Multi-stage build
# Stage 1: Build
FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN --mount=type=cache,id=maven-repo,target=/root/.m2,sharing=locked mvn -B -Dmaven.wagon.http.retryHandler.count=5 clean package -DskipTests

# OpenTelemetry Java agent: fetched from Maven Central (strict checksums, shared cache) and size-checked at build time
RUN --mount=type=cache,id=maven-repo,target=/root/.m2,sharing=locked \
    mvn -B -q -C org.apache.maven.plugins:maven-dependency-plugin:3.6.1:get \
        -Dartifact=io.opentelemetry.javaagent:opentelemetry-javaagent:2.10.0 -Dtransitive=false \
    && mkdir -p /otel \
    && cp /root/.m2/repository/io/opentelemetry/javaagent/opentelemetry-javaagent/2.10.0/opentelemetry-javaagent-2.10.0.jar /otel/opentelemetry-javaagent.jar \
    && test "$(stat -c%s /otel/opentelemetry-javaagent.jar)" -gt 20000000

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar

# OpenTelemetry Java agent (enabled via JAVA_TOOL_OPTIONS in docker-compose)
COPY --from=build /otel/opentelemetry-javaagent.jar /otel/opentelemetry-javaagent.jar
RUN chmod 755 /otel && chmod 644 /otel/opentelemetry-javaagent.jar

# Create non-root user
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser:appgroup

# Expose port
EXPOSE 8083

# Health check
HEALTHCHECK --interval=10s --timeout=3s --start-period=60s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8083/api/actuator/health || exit 1

# Entry point
ENTRYPOINT ["java","-jar","/app/app.jar"]