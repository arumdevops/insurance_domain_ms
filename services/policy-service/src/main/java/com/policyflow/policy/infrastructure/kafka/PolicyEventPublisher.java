package com.policyflow.policy.infrastructure.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.policyflow.policy.domain.event.QuoteCreatedEvent;
import com.policyflow.policy.domain.event.QuoteApprovedEvent;
import com.policyflow.policy.domain.event.PolicyBoundEvent;
import com.policyflow.policy.domain.event.PolicyActivatedEvent;
import com.policyflow.policy.domain.event.PolicyVersionCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PolicyEventPublisher {

    private static final String POLICY_EVENTS_TOPIC = "policy.events";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void publishQuoteCreated(QuoteCreatedEvent event) {
        try {
            String json = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(POLICY_EVENTS_TOPIC, event.getQuoteId().toString(), json);
            log.info("Published QuoteCreatedEvent for quoteId: {}", event.getQuoteId());
        } catch (Exception e) {
            log.error("Failed to publish QuoteCreatedEvent", e);
        }
    }

    public void publishQuoteApproved(QuoteApprovedEvent event) {
        try {
            String json = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(POLICY_EVENTS_TOPIC, event.getQuoteId().toString(), json);
            log.info("Published QuoteApprovedEvent for quoteId: {}", event.getQuoteId());
        } catch (Exception e) {
            log.error("Failed to publish QuoteApprovedEvent", e);
        }
    }

    public void publishPolicyBound(PolicyBoundEvent event) {
        try {
            String json = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(POLICY_EVENTS_TOPIC, event.getPolicyId().toString(), json);
            log.info("Published PolicyBoundEvent for policyId: {}", event.getPolicyId());
        } catch (Exception e) {
            log.error("Failed to publish PolicyBoundEvent", e);
        }
    }

    public void publishPolicyActivated(PolicyActivatedEvent event) {
        try {
            String json = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(POLICY_EVENTS_TOPIC, event.getPolicyId().toString(), json);
            log.info("Published PolicyActivatedEvent for policyId: {}", event.getPolicyId());
        } catch (Exception e) {
            log.error("Failed to publish PolicyActivatedEvent", e);
        }
    }

    public void publishPolicyVersionCreated(PolicyVersionCreatedEvent event) {
        try {
            String json = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(POLICY_EVENTS_TOPIC, event.getPolicyId().toString(), json);
            log.info("Published PolicyVersionCreatedEvent for policyId: {}", event.getPolicyId());
        } catch (Exception e) {
            log.error("Failed to publish PolicyVersionCreatedEvent", e);
        }
    }
}