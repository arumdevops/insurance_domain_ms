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
public class QuoteCreatedEvent {

    private UUID eventId;
    private UUID quoteId;
    private UUID customerId;
    private String status;
    private Instant timestamp;
    private UUID correlationId;

    public static QuoteCreatedEvent from(Quote quote, UUID correlationId) {
        return QuoteCreatedEvent.builder()
                .eventId(UUID.randomUUID())
                .quoteId(quote.getQuoteId())
                .customerId(quote.getCustomerId())
                .status(quote.getStatus().toString())
                .timestamp(Instant.now())
                .correlationId(correlationId)
                .build();
    }
}