package com.policyflow.claims.domain.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "claims")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Claim {

    @Id
    @GeneratedValue
    private UUID claimId;

    @Column(nullable = false)
    private UUID policyId;

    @Column(nullable = false)
    private UUID customerId;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ClaimStatus status;

    @Column(nullable = false)
    private LocalDate incidentDate;

    private String incidentDescription;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal claimedAmount;

    @Column(precision = 10, scale = 2)
    private BigDecimal settledAmount;

    // Fields for risk assessment (optional)
    private BigDecimal riskScore; // between 0 and 1
    private String riskLevel; // LOW, MEDIUM, HIGH

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Version
    private Integer version;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public enum ClaimStatus {
        SUBMITTED,
        VALIDATING,
        COVERAGE_VERIFIED,
        UNDER_REVIEW,
        APPROVED,
        REJECTED,
        SETTLED
    }
}