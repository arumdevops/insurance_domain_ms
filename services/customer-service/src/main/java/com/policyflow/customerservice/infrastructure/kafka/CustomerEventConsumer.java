package com.policyflow.customerservice.infrastructure.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.policyflow.customerservice.domain.event.CustomerCreatedEvent;
import com.policyflow.customerservice.domain.event.CustomerUpdatedEvent;
import com.policyflow.customerservice.domain.model.Customer;
import com.policyflow.customerservice.domain.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class CustomerEventConsumer {

    private final CustomerRepository customerRepository;
    private final ObjectMapper objectMapper;

    @KafkaListener(
        topics = "customer.events",
        groupId = "customer-service-audit",
        containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeCustomerEvent(ConsumerRecord<String, String> record) {
        try {
            String key = record.key();
            String value = record.value();
            log.info("Received customer event - key: {}, value: {}", key, value);

            // Determine event type based on some header or we can inspect the JSON
            // For simplicity, we'll assume all events in this topic are customer events
            // In a real system, we might have separate topics or use headers

            // Try to parse as CustomerCreatedEvent first
            try {
                CustomerCreatedEvent event = objectMapper.readValue(value, CustomerCreatedEvent.class);
                log.info("Processing CustomerCreatedEvent for customerId: {}", event.getCustomerId());
                // We could create a local copy or just acknowledge - for now, we just log
                // In a real audit service, we would store this event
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