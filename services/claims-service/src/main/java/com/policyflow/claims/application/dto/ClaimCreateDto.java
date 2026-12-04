package com.policyflow.claims.application.dto;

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
public class ClaimCreateDto {

    @NotNull(message = "Policy ID is required")
    private UUID policyId;

    @NotNull(message = "Customer ID is required")
    private UUID customerId;

    @NotNull(message = "Incident date is required")
    @PastOrPresent(message = "Incident date cannot be in the future")
    private LocalDate incidentDate;

    @Size(max = 255, message = "Description must not exceed 255 characters")
    private String incidentDescription;

    @NotNull(message = "Claimed amount is required")
    @Positive(message = "Claimed amount must be positive")
    @Digits(integer = 8, fraction = 2, message = "Claimed amount must be a valid number")
    private BigDecimal claimedAmount;
}