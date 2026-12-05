package com.policyflow.policy.infrastructure.client;

import com.policyflow.policy.infrastructure.web.CorrelationIdFilter;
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

import java.util.UUID;
import java.util.function.Supplier;

/** Synchronous lookup against customer-service, protected by a timeout, retry and circuit breaker. */
@Component
public class CustomerClient {
    private static final Logger log = LoggerFactory.getLogger(CustomerClient.class);
    private static final String INSTANCE = "customerClient";

    private final RestClient rest;
    private final CircuitBreaker breaker;
    private final Retry retry;

    public CustomerClient(RestClient.Builder builder,
                          CircuitBreakerRegistry breakers,
                          RetryRegistry retries,
                          @Value("${policyflow.clients.customer.base-url}") String baseUrl,
                          @Value("${policyflow.clients.customer.connect-timeout-ms:1000}") int connectTimeoutMs,
                          @Value("${policyflow.clients.customer.read-timeout-ms:2000}") int readTimeoutMs) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(connectTimeoutMs);
        factory.setReadTimeout(readTimeoutMs);
        this.rest = builder.baseUrl(baseUrl).requestFactory(factory).build();
        this.breaker = breakers.circuitBreaker(INSTANCE);
        this.retry = retries.retry(INSTANCE);
    }

    /** @return true if the customer exists, false if customer-service answered 404; 503 if it cannot be reached. */
    public boolean exists(UUID customerId) {
        Supplier<Boolean> call = () -> {
            try {
                rest.get().uri("/api/v1/customers/{id}", customerId)
                        .header(CorrelationIdFilter.HEADER, CorrelationIdFilter.current().toString())
                        .retrieve()
                        .toBodilessEntity();
                return true;
            } catch (HttpClientErrorException.NotFound e) {
                return false; // a clean "not found" is a valid answer, not a failure for the breaker
            }
        };
        try {
            return Retry.decorateSupplier(retry, CircuitBreaker.decorateSupplier(breaker, call)).get();
        } catch (CallNotPermittedException e) {
            log.warn("customer-service circuit breaker is open, failing fast");
            throw unavailable(e);
        } catch (RestClientException e) {
            log.warn("customer-service call failed: {}", e.getMessage());
            throw unavailable(e);
        }
    }

    private static ResponseStatusException unavailable(Exception cause) {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "customer-service is unavailable", cause);
    }
}
