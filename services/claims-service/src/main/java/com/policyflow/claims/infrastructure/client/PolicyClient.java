package com.policyflow.claims.infrastructure.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.policyflow.claims.infrastructure.web.CorrelationIdFilter;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.Retry;
import io.github.resilience4j.retry.RetryRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

/** Synchronous lookup against policy-service, protected by a timeout, retry and circuit breaker. */
@Component
public class PolicyClient {
    private static final Logger log = LoggerFactory.getLogger(PolicyClient.class);
    private static final String INSTANCE = "policyClient";

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PolicySummary(UUID policyId, UUID customerId, String status) {
    }

    private final RestClient rest;
    private final CircuitBreaker breaker;
    private final Retry retry;

    public PolicyClient(RestClient.Builder builder,
                        CircuitBreakerRegistry breakers,
                        RetryRegistry retries,
                        @Value("${policyflow.clients.policy.base-url}") String baseUrl,
                        @Value("${policyflow.clients.policy.connect-timeout-ms:1000}") int connectTimeoutMs,
                        @Value("${policyflow.clients.policy.read-timeout-ms:2000}") int readTimeoutMs) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeoutMs);
        factory.setReadTimeout(readTimeoutMs);
        this.rest = builder.baseUrl(baseUrl).requestFactory(factory).build();
        this.breaker = breakers.circuitBreaker(INSTANCE);
        this.retry = retries.retry(INSTANCE);
    }

    /** @return the policy, empty if policy-service answered 404; 503 if it cannot be reached. */
    public Optional<PolicySummary> find(UUID policyId) {
        Supplier<Optional<PolicySummary>> call = () -> {
            try {
                return Optional.ofNullable(rest.get().uri("/api/v1/policies/{id}", policyId)
                        .header(CorrelationIdFilter.HEADER, CorrelationIdFilter.current().toString())
                        .retrieve()
                        .body(PolicySummary.class));
            } catch (HttpClientErrorException.NotFound e) {
                return Optional.empty(); // a clean "not found" is a valid answer, not a failure for the breaker
            }
        };
        try {
            return Retry.decorateSupplier(retry, CircuitBreaker.decorateSupplier(breaker, call)).get();
        } catch (CallNotPermittedException e) {
            log.warn("policy-service circuit breaker is open, failing fast");
            throw unavailable(e);
        } catch (RestClientException e) {
            log.warn("policy-service call failed: {}", e.getMessage());
            throw unavailable(e);
        }
    }

    private static ResponseStatusException unavailable(Exception cause) {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "policy-service is unavailable", cause);
    }
}
