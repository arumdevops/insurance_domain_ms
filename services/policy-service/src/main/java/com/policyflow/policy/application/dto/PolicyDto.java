package com.policyflow.policy.application.dto;

import com.policyflow.policy.domain.model.Policy;

import java.util.UUID;

public record PolicyDto(UUID policyId, UUID customerId, String status) {
    public static PolicyDto from(Policy p) {
        return new PolicyDto(p.getPolicyId(), p.getCustomerId(), p.getStatus().name());
    }
}
