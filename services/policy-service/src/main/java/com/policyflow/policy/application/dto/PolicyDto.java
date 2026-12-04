package com.policyflow.policy.application.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolicyDto {

    private UUID policyId;

    @NotNull(message = "Customer ID is required")
    private UUID customerId;

    @NotNull(message = "Status is required")
    private String status; // BOUND, ACTIVE, SUSPENDED, CANCELLED, EXPIRED, RENEWED

    // Note: policy version information would be in separate endpoints for version history
}