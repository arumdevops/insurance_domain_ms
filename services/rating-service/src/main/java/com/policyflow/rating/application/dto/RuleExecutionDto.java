package com.policyflow.rating.application.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RuleExecutionDto {
    private UUID executionId;
    private UUID ruleId;
    private UUID ruleVersionId;
    private String evaluationResult;
    private BigDecimal premiumAdjustmentFactor;
    private String contextType;
    private UUID contextId;
    private LocalDateTime evaluatedAt;
}
