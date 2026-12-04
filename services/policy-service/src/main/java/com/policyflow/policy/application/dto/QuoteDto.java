package com.policyflow.policy.application.dto;

import com.policyflow.policy.domain.model.Quote;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record QuoteDto(UUID quoteId, UUID customerId, UUID policyId, String status,
                       BigDecimal premiumAmount, LocalDate effectiveDate, LocalDate expirationDate) {
    public static QuoteDto from(Quote q) {
        return new QuoteDto(q.getQuoteId(), q.getCustomerId(), q.getPolicyId(), q.getStatus().name(),
                q.getPremiumAmount(), q.getEffectiveDate(), q.getExpirationDate());
    }
}
