package com.policyflow.policy.application.dto;

import com.policyflow.policy.domain.model.Endorsement.EndorsementType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EndorsementRequest(
        @NotNull EndorsementType type,
        @NotNull @Digits(integer = 8, fraction = 2) BigDecimal premiumChange,
        @NotNull LocalDate effectiveDate,
        String description) {
}
