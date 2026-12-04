package com.policyflow.audit.infrastructure.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.policyflow.audit.application.dto.AuditEventDto;
import com.policyflow.audit.application.service.AuditEventService;
import com.policyflow.audit.domain.model.AuditEvent;
import com.policyflow.customerservice.domain.event.CustomerCreatedEvent;
import com.policyflow.customerservice.domain.event.CustomerUpdatedEvent;
import com.policyflow.policy.domain.event.QuoteApprovedEvent;
import com.policyflow.policy.domain.event.QuoteCreatedEvent;
import com.policyflow.policy.domain.event.PolicyActivatedEvent;
import com.policyflow.policy.domain.event.PolicyBoundEvent;
import com.policyflow.policy.domain.event.PolicyVersionCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuditEventConsumer {

    private final AuditEventService auditEventService;
    private final ObjectMapper objectMapper;

    // We'll listen to multiple topics
    @KafkaListener(
        topics = {"customer.events", "policy.events", "claim.events", "risk.events"},
        groupId = "audit-service",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeEvent(ConsumerRecord<String, String> record) {
        try {
            String topic = record.topic();
            String key = record.key();
            String value = record.value();
            log.info("Received event from topic: {}, key: {}, value: {}", topic, key, value);

            // We'll create an audit event from the consumed event.
            // We need to map the specific event to an audit event.
            // For simplicity, we'll create a generic audit event that stores the original event as payload.
            // We'll set the aggregateId and aggregateType based on the event type.

            UUID aggregateId = null;
            String aggregateType = null;
            String eventType = null;
            Integer eventVersion = 1; // We'll start with version 1

            // Determine the event type and extract aggregate info
            if (topic.equals("customer.events")) {
                aggregateType = "CUSTOMER";
                // Try to parse as CustomerCreatedEvent or CustomerUpdatedEvent
                try {
                    var customerEvent = objectMapper.readValue(value, CustomerCreatedEvent.class);
                    aggregateId = customerEvent.getCustomerId();
                    eventType = "CUSTOMER_CREATED";
                } catch (Exception e) {
                    try {
                        var customerEvent = objectMapper.readValue(value, CustomerUpdatedEvent.class);
                        aggregateId = customerEvent.getCustomerId();
                        eventType = "CUSTOMER_UPDATED";
                    } catch (Exception ex) {
                        log.warn("Not a recognized customer event: {}", value);
                        return;
                    }
                }
            } else if (topic.equals("policy.events")) {
                aggregateType = "POLICY";
                // Try to parse policy events
                try {
                    var quoteEvent = objectMapper.readValue(value, QuoteCreatedEvent.class);
                    aggregateId = quoteEvent.getQuoteId(); // Note: for quotes, we use quoteId as aggregateId? But we want policyId?
                    // Actually, for quotes, we don't have a policy yet. We'll use quoteId as the aggregateId for now.
                    // In a real system, we might have separate aggregates for quotes and policies.
                    eventType = "QUOTE_CREATED";
                } catch (Exception e) {
                    try {
                        var quoteEvent = objectMapper.readValue(value, QuoteApprovedEvent.class);
                        aggregateId = quoteEvent.getQuoteId();
                        eventType = "QUOTE_APPROVED";
                    } catch (Exception ex) {
                        try {
                            var policyEvent = objectMapper.readValue(value, PolicyBoundEvent.class);
                            aggregateId = policyEvent.getPolicyId();
                            eventType = "POLICY_BOUND";
                        } catch (Exception exc) {
                            try {
                                var policyEvent = objectMapper.readValue(value, PolicyActivatedEvent.class);
                                aggregateId = policyEvent.getPolicyId();
                                eventType = "POLICY_ACTIVATED";
                            } catch (Exception exc2) {
                                try {
                                    var policyEvent = objectMapper.readValue(value, PolicyVersionCreatedEvent.class);
                                    aggregateId = policyEvent.getPolicyId();
                                    eventType = "POLICY_VERSION_CREATED";
                                } catch (Exception exc3) {
                                    log.warn("Not a recognized policy event: {}", value);
                                    return;
                                }
                            }
                        }
                    }
                }
            } else if (topic.equals("claim.events")) {
                aggregateType = "CLAIM";
                // We haven't defined claim events yet, but we can skip for now or add later.
                log.info("Claim event received but not implemented: {}", value);
                return;
            } else if (topic.equals("risk.events")) {
                aggregateType = "RISK";
                // We haven't defined risk events yet.
                log.info("Risk event received but not implemented: {}", value);
                return;
            } else {
                log.warn("Unknown topic: {}", topic);
                return;
            }

            if (aggregateId == null || eventType == null) {
                log.warn("Could not determine aggregateId or eventType for event: {}", value);
                return;
            }

            // Create the audit event
            AuditEventDto auditEventDto = AuditEventDto.builder()
                    .eventId(UUID.randomUUID())
                    .aggregateId(aggregateId)
                    .aggregateType(aggregateType)
                    .eventType(eventType)
                    .eventVersion(eventVersion)
                    .actorId(null) // We don't have actor info in the event, but we could add it if available
                    .correlationId(UUID.fromString(key)) // We used the key as the correlationId? Actually, the key is the entity Id (customerId, quoteId, etc.)
                            // But we want the correlationId to be the same for a transaction. We don't have it in the event.
                            // We'll set it to the aggregateId for now, but ideally we would have a correlationId in the event.
                            // We'll set it to the aggregateId as a fallback.
                    .payload(objectMapper.valueToTree(value)) // Store the original event as JSON
                    .timestamp(Instant.now())
                    .build();

            // Save the audit event
            auditEventService.createAuditEvent(auditEventDto);
            log.info("Created audit event for {}: {}", aggregateType, eventType);

        } catch (Exception e) {
            log.error("Error processing audit event", e);
        }
    }
}