package com.policyflow.policy.application.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record QuoteRequest(
        @NotNull UUID customerId,
        @NotNull @Positive @Digits(integer = 8, fraction = 2) BigDecimal premiumAmount,
        @NotNull LocalDate effectiveDate,
        @NotNull LocalDate expirationDate) {
}
