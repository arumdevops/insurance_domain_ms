package com.policyflow.claims.domain.event;

import com.policyflow.claims.domain.model.Claim;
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
    private String eventType;
    private UUID claimId;
    private UUID policyId;
    private UUID customerId;
    private Instant timestamp;
    private UUID correlationId;

    public static ClaimCreatedEvent from(Claim claim, UUID correlationId) {
        return ClaimCreatedEvent.builder()
                .eventId(UUID.randomUUID())
                .eventType("CLAIM_CREATED")
                .claimId(claim.getClaimId())
                .policyId(claim.getPolicyId())
                .customerId(claim.getCustomerId())
                .timestamp(Instant.now())
                .correlationId(correlationId)
                .build();
    }
}