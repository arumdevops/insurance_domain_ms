package com.policyflow.policy.domain.event;

import com.policyflow.policy.domain.model.Quote;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuoteApprovedEvent {

    private UUID eventId;
    private UUID quoteId;
    private UUID customerId;
    private Instant timestamp;
    private UUID correlationId;

    public static QuoteApprovedEvent from(Quote quote, UUID correlationId) {
        return QuoteApprovedEvent.builder()
                .eventId(UUID.randomUUID())
                .quoteId(quote.getQuoteId())
                .customerId(quote.getCustomerId())
                .timestamp(Instant.now())
                .correlationId(correlationId)
                .build();
    }
}