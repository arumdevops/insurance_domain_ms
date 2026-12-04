package com.policyflow.policy.application.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuoteDto {

    private UUID quoteId;

    @NotNull(message = "Customer ID is required")
    private UUID customerId;

    private UUID policyId;

    @NotNull(message = "Status is required")
    private String status; // QUOTED, UNDERWRITING, APPROVED, REJECTED

    @Digits(integer = 10, fraction = 2, message = "Premium amount must be a valid number")
    private BigDecimal premiumAmount;

    @PastOrPresent(message = "Effective date must be in the past or present")
    private LocalDate effectiveDate;

    @FutureOrPresent(message = "Expiration date must be in the present or future")
    private LocalDate expirationDate;
}