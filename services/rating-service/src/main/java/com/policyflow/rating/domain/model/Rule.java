package com.policyflow.rating.domain.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "rules")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Rule {

    @Id
    @GeneratedValue
    private UUID ruleId;

    @Column(nullable = false, unique = true)
    private String ruleCode; // e.g., DRIVER_AGE_UNDER_18

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private RuleType type;

    @Column(nullable = false)
    private String conditionExpression; // e.g., "driver.age < 18"

    @Column(nullable = false)
    private String actionExpression; // e.g., "REJECT" or "premium * 1.25"

    @Column(nullable = false)
    private Integer priority; // Lower numbers = higher priority

    @Column(nullable = false)
    private Boolean isActive = true;

    @Column(name = "effective_from")
    private LocalDateTime effectiveFrom;

    @Column(name = "effective_to")
    private LocalDateTime effectiveTo;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum RuleType {
        ELIGIBILITY,
        UNDERWRITING,
        PREMIUM_ADJUSTMENT,
        SURCHARGE
    }
}