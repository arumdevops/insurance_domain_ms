package com.policyflow.policy.application.service;

import com.policyflow.policy.infrastructure.web.CorrelationIdFilter;
import com.policyflow.policy.application.dto.QuoteDto;
import com.policyflow.policy.application.dto.QuoteRequest;
import com.policyflow.policy.domain.event.PolicyBoundEvent;
import com.policyflow.policy.domain.event.QuoteApprovedEvent;
import com.policyflow.policy.domain.event.QuoteCreatedEvent;
import com.policyflow.policy.domain.model.Policy;
import com.policyflow.policy.domain.model.PolicyVersion;
import com.policyflow.policy.domain.model.Quote;
import com.policyflow.policy.domain.model.Quote.QuoteStatus;
import com.policyflow.policy.domain.repository.PolicyRepository;
import com.policyflow.policy.domain.repository.PolicyVersionRepository;
import com.policyflow.policy.domain.repository.QuoteRepository;
import com.policyflow.policy.infrastructure.kafka.PolicyEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class QuoteService {
    private final QuoteRepository quotes;
    private final PolicyRepository policies;
    private final PolicyVersionRepository versions;
    private final PolicyEventPublisher events;

    public QuoteDto create(QuoteRequest request) {
        if (!request.expirationDate().isAfter(request.effectiveDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "expirationDate must be after effectiveDate");
        }
        Quote quote = new Quote();
        quote.setCustomerId(request.customerId());
        quote.setPremiumAmount(request.premiumAmount());
        quote.setEffectiveDate(request.effectiveDate());
        quote.setExpirationDate(request.expirationDate());
        quote.setStatus(QuoteStatus.QUOTED);
        Quote saved = quotes.save(quote);
        events.publishQuoteCreated(QuoteCreatedEvent.from(saved, CorrelationIdFilter.current()));
        return QuoteDto.from(saved);
    }

    public QuoteDto get(UUID id) {
        return QuoteDto.from(find(id));
    }

    public QuoteDto submit(UUID id) {
        Quote quote = find(id);
        require(quote.getStatus() == QuoteStatus.QUOTED, quote);
        quote.setStatus(QuoteStatus.UNDERWRITING);
        return QuoteDto.from(quote);
    }

    public QuoteDto approve(UUID id) {
        Quote quote = find(id);
        require(quote.getStatus() == QuoteStatus.UNDERWRITING, quote);
        quote.setStatus(QuoteStatus.APPROVED);
        events.publishQuoteApproved(QuoteApprovedEvent.from(quote, CorrelationIdFilter.current()));
        return QuoteDto.from(quote);
    }

    public QuoteDto bind(UUID id) {
        Quote quote = find(id);
        require(quote.getStatus() == QuoteStatus.APPROVED, quote);

        Policy policy = new Policy();
        policy.setCustomerId(quote.getCustomerId());
        policy.setStatus(Policy.PolicyStatus.BOUND);
        Policy savedPolicy = policies.save(policy);

        PolicyVersion version = new PolicyVersion();
        version.setPolicy(savedPolicy);
        version.setVersionNumber(1);
        version.setEffectiveFrom(quote.getEffectiveDate());
        version.setStatus(Policy.PolicyStatus.BOUND);
        version.setPremiumAmount(quote.getPremiumAmount());
        versions.save(version);

        quote.setPolicyId(savedPolicy.getPolicyId());
        quote.setStatus(QuoteStatus.BOUND);
        events.publishPolicyBound(PolicyBoundEvent.from(savedPolicy, CorrelationIdFilter.current()));
        return QuoteDto.from(quote);
    }

    public QuoteDto cancel(UUID id) {
        Quote quote = find(id);
        require(quote.getStatus() != QuoteStatus.BOUND && quote.getStatus() != QuoteStatus.REJECTED, quote);
        quote.setStatus(QuoteStatus.REJECTED);
        return QuoteDto.from(quote);
    }

    private Quote find(UUID id) {
        return quotes.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Quote not found"));
    }

    private void require(boolean allowed, Quote quote) {
        if (!allowed) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Not allowed in state " + quote.getStatus());
        }
    }
}
