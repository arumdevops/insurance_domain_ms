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
public class PolicyVersionDto {

    private UUID versionId;

    @NotNull(message = "Policy ID is required")
    private UUID policyId;

    @NotNull(message = "Version number is required")
    @Min(1, message = "Version number must be at least 1")
    private Integer versionNumber;

    @NotNull(message = "Effective from date is required")
    private LocalDate effectiveFrom;

    private LocalDate effectiveTo; // NULL means current version

    @NotNull(message = "Status is required")
    private String status; // BOUND, ACTIVE, SUSPENDED, CANCELLED, EXPIRED, RENEWED

    @NotNull(message = "Premium amount is required")
    @Digits(integer = 10, fraction = 2, message = "Premium amount must be a valid number")
    private BigDecimal premiumAmount;
}