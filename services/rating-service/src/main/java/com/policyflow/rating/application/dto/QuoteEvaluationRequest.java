package com.policyflow.rating.application.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.Map;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class QuoteEvaluationRequest {

    @NotNull(message = "Quote ID is required")
    private UUID quoteId;

    @NotNull(message = "Attributes map is required")
    private Map<String, Object> attributes; // e.g., driver.age, vehicle.year, etc.
}