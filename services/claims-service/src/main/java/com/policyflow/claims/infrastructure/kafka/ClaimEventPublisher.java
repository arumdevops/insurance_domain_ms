package com.policyflow.claims.infrastructure.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.policyflow.claims.domain.event.ClaimCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClaimEventPublisher {

    private static final String CLAIM_EVENTS_TOPIC = "claim.events";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void publishClaimCreated(ClaimCreatedEvent event) {
        try {
            String json = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(CLAIM_EVENTS_TOPIC, event.getClaimId().toString(), json);
            log.info("Published ClaimCreatedEvent for claimId: {}", event.getClaimId());
        } catch (Exception e) {
            log.error("Failed to publish ClaimCreatedEvent", e);
        }
    }
}