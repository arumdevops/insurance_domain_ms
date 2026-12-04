package com.policyflow.policy.application.service;

import com.policyflow.policy.application.dto.QuoteDto;
import com.policyflow.policy.domain.event.QuoteApprovedEvent;
import com.policyflow.policy.domain.event.QuoteCreatedEvent;
import com.policyflow.policy.domain.model.Quote;
import com.policyflow.policy.domain.repository.QuoteRepository;
import com.policyflow.policy.domain.repository.PolicyRepository;
import com.policyflow.policy.domain.repository.PolicyVersionRepository;
import com.policyflow.policy.infrastructure.kafka.PolicyEventPublisher;
import lombok.RequiredArgsConstructor;
import org.mapstruct.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class QuoteService {

    private final QuoteRepository quoteRepository;
    private final PolicyRepository policyRepository;
    private final PolicyVersionRepository policyVersionRepository;
    private final QuoteMapper quoteMapper;
    private final PolicyEventPublisher policyEventPublisher;

    public QuoteDto createQuote(QuoteDto quoteDto) {
        Quote quote = quoteMapper.toEntity(quoteDto);
        Quote savedQuote = quoteRepository.save(quote);
        // Publish event
        QuoteCreatedEvent event = QuoteCreatedEvent.from(savedQuote, UUID.randomUUID());
        policyEventPublisher.publishQuoteCreated(event);
        return quoteMapper.toDto(savedQuote);
    }

    public Optional<QuoteDto> getQuoteById(UUID quoteId) {
        return quoteRepository.findByQuoteId(quoteId)
                .map(quoteMapper::toDto);
    }

    @Transactional
    public Optional<QuoteDto> bindQuote(UUID quoteId) {
        return quoteRepository.findByQuoteId(quoteId)
                .map(quote -> {
                    // Check if quote is in APPROVED state
                    if (!quote.getStatus().equals(Quote.QuoteStatus.APPROVED)) {
                        throw new IllegalStateException("Quote must be in APPROVED state to bind");
                    }
                    // Create a policy from the quote
                    Policy policy = new Policy();
                    policy.setCustomerId(quote.getCustomerId());
                    policy.setStatus(Policy.PolicyStatus.BOUND);
                    Policy savedPolicy = policyRepository.save(policy);

                    // Create the first version of the policy
                    PolicyVersion policyVersion = new PolicyVersion();
                    policyVersion.setPolicy(savedPolicy);
                    policyVersion.setVersionNumber(1);
                    policyVersion.setEffectiveFrom(quote.getEffectiveDate());
                    policyVersion.setEffectiveTo(null); // Current version
                    policyVersion.setStatus(Policy.PolicyStatus.BOUND);
                    policyVersion.setPremiumAmount(quote.getPremiumAmount());
                    policyVersionRepository.save(policyVersion);

                    // Update the quote to point to the policy and change status
                    quote.setPolicyId(savedPolicy.getPolicyId());
                    quote.setStatus("BOUND"); // Using string for now, but we should update the enum to include BOUND
                    Quote updatedQuote = quoteRepository.save(quote);
                    // Publish events
                    PolicyBoundEvent policyBoundEvent = PolicyBoundEvent.from(savedPolicy, UUID.randomUUID());
                    policyEventPublisher.publishPolicyBound(policyBoundEvent);

                    return quoteMapper.toDto(updatedQuote);
                });
    }

    public Optional<QuoteDto> cancelQuote(UUID quoteId) {
        return quoteRepository.findByQuoteId(quoteId)
                .map(quote -> {
                    // Only allow cancellation if not already bound or active
                    if (quote.getStatus().equals(Quote.QuoteStatus.APPROVED) ||
                        quote.getStatus().equals(Quote.QuoteStatus.QUOTED) ||
                        quote.getStatus().equals(Quote.QuoteStatus.UNDERWRITING)) {
                        quote.setStatus(Quote.QuoteStatus.REJECTED); // Using REJECTED for cancellation of quote
                        Quote updatedQuote = quoteRepository.save(quote);
                        // Publish event? We don't have a QuoteCancelledEvent, but we can create one or use QuoteRejectedEvent?
                        // For now, we don't have a QuoteCancelledEvent. We'll skip for now.
                        return quoteMapper.toDto(updatedQuote);
                    } else {
                        throw new IllegalStateException("Quote cannot be cancelled in current state: " + quote.getStatus());
                    }
                });
    }

    // We need a method to approve a quote (called by underwriting)
    @Transactional
    public Optional<QuoteDto> approveQuote(UUID quoteId) {
        return quoteRepository.findByQuoteId(quoteId)
                .map(quote -> {
                    if (!quote.getStatus().equals(Quote.QuoteStatus.UNDERWRITING)) {
                        throw new IllegalStateException("Quote must be in UNDERWRITING state to approve");
                    }
                    quote.setStatus(Quote.QuoteStatus.APPROVED);
                    Quote updatedQuote = quoteRepository.save(quote);
                    // Publish event
                    QuoteApprovedEvent event = QuoteApprovedEvent.from(updatedQuote, UUID.randomUUID());
                    policyEventPublisher.publishQuoteApproved(event);
                    return quoteMapper.toDto(updatedQuote);
                });
    }
}