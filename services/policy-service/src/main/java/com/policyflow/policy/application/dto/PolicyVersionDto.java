package com.policyflow.policy.application.dto;

import com.policyflow.policy.domain.model.PolicyVersion;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record PolicyVersionDto(UUID versionId, UUID policyId, Integer versionNumber, LocalDate effectiveFrom,
                               LocalDate effectiveTo, String status, BigDecimal premiumAmount) {
    public static PolicyVersionDto from(PolicyVersion v) {
        return new PolicyVersionDto(v.getVersionId(), v.getPolicy().getPolicyId(), v.getVersionNumber(),
                v.getEffectiveFrom(), v.getEffectiveTo(), v.getStatus().name(), v.getPremiumAmount());
    }
}
