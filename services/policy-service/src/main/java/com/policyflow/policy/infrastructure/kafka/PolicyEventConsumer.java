package com.policyflow.policy.infrastructure.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.policyflow.customerservice.domain.event.CustomerCreatedEvent;
import com.policyflow.customerservice.domain.event.CustomerUpdatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PolicyEventConsumer {

    private final ObjectMapper objectMapper;

    @KafkaListener(
        topics = "customer.events",
        groupId = "policy-service-customer-sync",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeCustomerEvent(ConsumerRecord<String, String> record) {
        try {
            String value = record.value();
            log.info("Received customer event for policy service sync: {}", value);

            // Try to parse as CustomerCreatedEvent
            try {
                CustomerCreatedEvent event = objectMapper.readValue(value, CustomerCreatedEvent.class);
                log.info("Processing CustomerCreatedEvent for customerId: {}", event.getCustomerId());
                // In a real implementation, we would create a local customer reference or cache
                // For now, we just log that we received it
            } catch (Exception e) {
                // Not a CustomerCreatedEvent, try CustomerUpdatedEvent
                try {
                    CustomerUpdatedEvent event = objectMapper.readValue(value, CustomerUpdatedEvent.class);
                    log.info("Processing CustomerUpdatedEvent for customerId: {}", event.getCustomerId());
                } catch (Exception ex) {
                    log.error("Failed to parse customer event", ex);
                }
            }
        } catch (Exception e) {
            log.error("Error processing customer event", e);
        }
    }
}