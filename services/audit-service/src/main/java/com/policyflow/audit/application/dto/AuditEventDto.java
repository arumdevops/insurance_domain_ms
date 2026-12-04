package com.policyflow.audit.application.dto;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditEventDto {

    private UUID eventId;

    private UUID aggregateId;

    private String aggregateType;

    private String eventType;

    private Integer eventVersion;

    private UUID actorId;

    private UUID correlationId;

    private JsonNode payload;

    private Instant timestamp;
}