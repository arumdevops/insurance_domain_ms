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
public class PolicyActivatedEvent {

    private UUID eventId;
    private UUID policyId;
    private UUID customerId;
    private Instant timestamp;
    private UUID correlationId;

    public static PolicyActivatedEvent from(Policy policy, UUID correlationId) {
        return PolicyActivatedEvent.builder()
                .eventId(UUID.randomUUID())
                .policyId(policy.getPolicyId())
                .customerId(policy.getCustomerId())
                .timestamp(Instant.now())
                .correlationId(correlationId)
                .build();
    }
}