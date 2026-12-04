package com.policyflow.claims.domain.event;

import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClaimCreatedEvent {

    private UUID eventId;
    private UUID claimId;
    private UUID policyId;
    private UUID customerId;
    private Instant timestamp;
    private UUID correlationId;

    public static ClaimCreatedEvent from(Claim claim, UUID correlationId) {
        return ClaimCreatedEvent.builder()
                .eventId(UUID.randomUUID())
                .claimId(claim.getClaimId())
                .policyId(claim.getPolicyId())
                .customerId(claim.getCustomerId())
                .timestamp(Instant.now())
                .correlationId(correlationId)
                .build();
    }
}