package com.policyflow.policy.domain.event;

import com.policyflow.policy.domain.model.PolicyVersion;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PolicyVersionCreatedEvent {

    private UUID eventId;
    private UUID policyId;
    private UUID versionId;
    private Integer versionNumber;
    private Instant timestamp;
    private UUID correlationId;

    public static PolicyVersionCreatedEvent from(PolicyVersion policyVersion, UUID correlationId) {
        return PolicyVersionCreatedEvent.builder()
                .eventId(UUID.randomUUID())
                .policyId(policyVersion.getPolicy().getPolicyId())
                .versionId(policyVersion.getVersionId())
                .versionNumber(policyVersion.getVersionNumber())
                .timestamp(Instant.now())
                .correlationId(correlationId)
                .build();
    }
}