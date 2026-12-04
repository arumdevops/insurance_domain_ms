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
    private LocalDate incidentDate;

    private String incidentDescription;

    @NotNull(message = "Claimed amount is required")
    @Digits(integer = 10, fraction = 2, message = "Claimed amount must be a valid number")
    private BigDecimal claimedAmount;
}