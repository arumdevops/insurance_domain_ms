package com.policyflow.policy.domain.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "endorsements")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Endorsement {

    @Id
    @GeneratedValue
    private UUID endorsementId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id", nullable = false)
    private Policy policy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "version_id", nullable = false)
    private PolicyVersion versionId;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private EndorsementType type;

    @Column(name = "premium_change", precision = 10, scale = 2)
    private BigDecimal premiumChange;

    @Column(name = "effective_date", nullable = false)
    private LocalDate effectiveDate;

    private String description;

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

    public enum EndorsementType {
        DRIVER_ADDITION,
        DRIVER_REMOVAL,
        VEHICLE_ADDITION,
        VEHICLE_REMOVAL,
        COVERAGE_CHANGE,
        ADDRESS_CHANGE
    }
}