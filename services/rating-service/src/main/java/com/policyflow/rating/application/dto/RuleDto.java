package com.policyflow.rating.application.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RuleDto {

    private UUID ruleId;

    @NotBlank(message = "Rule code is required")
    @Size(max = 50, message = "Rule code must not exceed 50 characters")
    private String ruleCode;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Rule type is required")
    private String type; // ELIGIBILITY, UNDERWRITING, PREMIUM_ADJUSTMENT, SURCHARGE

    @NotBlank(message = "Condition expression is required")
    private String conditionExpression; // e.g., "driver.age < 18"

    @NotBlank(message = "Action expression is required")
    private String actionExpression; // e.g., "REJECT" or "premium * 1.25"

    @NotNull(message = "Priority is required")
    @Min(value = 0, message = "Priority must be at least 0")
    private Integer priority; // Lower numbers = higher priority

    private Boolean isActive = true;

    private LocalDateTime effectiveFrom;

    private LocalDateTime effectiveTo;
}