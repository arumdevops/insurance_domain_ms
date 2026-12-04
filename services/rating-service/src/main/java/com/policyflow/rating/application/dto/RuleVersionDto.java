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
public class RuleVersionDto {

    private UUID versionId;

    @NotNull(message = "Rule ID is required")
    private UUID ruleId;

    @NotNull(message = "Version number is required")
    @Min(value = 1, message = "Version number must be at least 1")
    private Integer versionNumber;

    @NotBlank(message = "Condition expression is required")
    private String conditionExpression;

    @NotBlank(message = "Action expression is required")
    private String actionExpression;

    @NotNull(message = "Effective from date is required")
    private LocalDateTime effectiveFrom;

    private LocalDateTime effectiveTo;
}