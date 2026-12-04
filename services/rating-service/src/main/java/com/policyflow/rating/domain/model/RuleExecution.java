package com.policyflow.rating.domain.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "rule_executions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RuleExecution {

    @Id
    @GeneratedValue
    private UUID executionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rule_id", nullable = false)
    private Rule rule;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rule_version_id")
    private RuleVersion ruleVersion;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private RuleEvaluationResult evaluationResult;

    @Column(name = "premium_adjustment_factor", precision = 5, scale = 4)
    private BigDecimal premiumAdjustmentFactor = BigDecimal.ONE; // 1.0 = no change

    @Column(name = "context_type", nullable = false)
    private String contextType; // QUOTE, POLICY, CLAIM, etc.

    @Column(name = "context_id", nullable = false)
    private UUID contextId; // ID of the quote/policy/claim being evaluated

    @Column(name = "evaluated_at", nullable = false)
    private LocalDateTime evaluatedAt;

    @PrePersist
    protected void onCreate() {
        evaluatedAt = LocalDateTime.now();
    }

    public enum RuleEvaluationResult {
        ELIGIBLE,
        INELIGIBLE,
        PREMIUM_ADJUSTED,
        REFER_TO_UNDERWRITER
    }
}