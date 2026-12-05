package com.policyflow.policy.infrastructure.web.controller;

import com.policyflow.policy.application.dto.QuoteDto;
import com.policyflow.policy.application.dto.QuoteRequest;
import com.policyflow.policy.application.service.QuoteService;
import com.policyflow.policy.infrastructure.client.CustomerClient;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/quotes")
@RequiredArgsConstructor
public class QuoteController {
    private final QuoteService service;
    private final CustomerClient customers;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public QuoteDto create(@Valid @RequestBody QuoteRequest request) {
        // Checked here, outside QuoteService's transaction, so a slow customer-service never holds a DB connection.
        if (!customers.exists(request.customerId())) {
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "Customer " + request.customerId() + " not found");
        }
        return service.create(request);
    }

    @GetMapping("/{id}")
    public QuoteDto get(@PathVariable("id") UUID id) {
        return service.get(id);
    }

    @PostMapping("/{id}/submit")
    public QuoteDto submit(@PathVariable("id") UUID id) {
        return service.submit(id);
    }

    @PostMapping("/{id}/approve")
    public QuoteDto approve(@PathVariable("id") UUID id) {
        return service.approve(id);
    }

    @PostMapping("/{id}/bind")
    public QuoteDto bind(@PathVariable("id") UUID id) {
        return service.bind(id);
    }

    @PostMapping("/{id}/cancel")
    public QuoteDto cancel(@PathVariable("id") UUID id) {
        return service.cancel(id);
    }
}
