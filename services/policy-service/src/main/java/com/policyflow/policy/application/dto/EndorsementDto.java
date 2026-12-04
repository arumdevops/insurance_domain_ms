package com.policyflow.policy.application.dto;

import com.policyflow.policy.domain.model.Endorsement;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record EndorsementDto(UUID endorsementId, UUID policyId, UUID versionId, String type,
                             BigDecimal premiumChange, LocalDate effectiveDate, String description) {
    public static EndorsementDto from(Endorsement e) {
        return new EndorsementDto(e.getEndorsementId(), e.getPolicy().getPolicyId(), e.getVersion().getVersionId(),
                e.getType().name(), e.getPremiumChange(), e.getEffectiveDate(), e.getDescription());
    }
}
