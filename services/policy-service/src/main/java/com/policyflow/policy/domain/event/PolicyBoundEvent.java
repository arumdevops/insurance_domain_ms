package com.policyflow.policy.domain.event;

import com.policyflow.policy.domain.model.Policy;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolicyBoundEvent {

    private UUID eventId;
    private UUID policyId;
    private UUID customerId;
    private Instant timestamp;
    private UUID correlationId;

    public static PolicyBoundEvent from(Policy policy, UUID correlationId) {
        return PolicyBoundEvent.builder()
                .eventId(UUID.randomUUID())
                .policyId(policy.getPolicyId())
                .customerId(policy.getCustomerId())
                .timestamp(Instant.now())
                .correlationId(correlationId)
                .build();
    }
}