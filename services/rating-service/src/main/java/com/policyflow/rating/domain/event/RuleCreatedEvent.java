package com.policyflow.rating.domain.event;

import com.policyflow.rating.domain.model.Rule;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RuleCreatedEvent {

    private UUID eventId;
    private UUID ruleId;
    private String ruleCode;
    private String description;
    private String type;
    private String conditionExpression;
    private String actionExpression;
    private Integer priority;
    private Boolean isActive;
    private Instant effectiveFrom;
    private Instant effectiveTo;
    private Instant timestamp;
    private UUID correlationId;

    public static RuleCreatedEvent from(Rule rule, UUID correlationId) {
        return RuleCreatedEvent.builder()
                .eventId(UUID.randomUUID())
                .ruleId(rule.getRuleId())
                .ruleCode(rule.getRuleCode())
                .description(rule.getDescription())
                .type(rule.getType().toString())
                .conditionExpression(rule.getConditionExpression())
                .actionExpression(rule.getActionExpression())
                .priority(rule.getPriority())
                .isActive(rule.getIsActive())
                .effectiveFrom(rule.getEffectiveFrom() != null ? rule.getEffectiveFrom().toInstant(java.time.ZoneOffset.UTC) : null)
                .effectiveTo(rule.getEffectiveTo() != null ? rule.getEffectiveTo().toInstant(java.time.ZoneOffset.UTC) : null)
                .timestamp(Instant.now())
                .correlationId(correlationId)
                .build();
    }
}