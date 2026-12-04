package com.policyflow.customerservice.infrastructure.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.policyflow.customerservice.domain.event.CustomerCreatedEvent;
import com.policyflow.customerservice.domain.event.CustomerUpdatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerEventPublisher {

    private static final String CUSTOMER_EVENTS_TOPIC = "customer.events";

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void publishCustomerCreated(CustomerCreatedEvent event) {
        try {
            String json = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(CUSTOMER_EVENTS_TOPIC, event.getCustomerId().toString(), json);
            log.info("Published CustomerCreatedEvent for customerId: {}", event.getCustomerId());
        } catch (Exception e) {
            log.error("Failed to publish CustomerCreatedEvent", e);
        }
    }

    public void publishCustomerUpdated(CustomerUpdatedEvent event) {
        try {
            String json = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(CUSTOMER_EVENTS_TOPIC, event.getCustomerId().toString(), json);
            log.info("Published CustomerUpdatedEvent for customerId: {}", event.getCustomerId());
        } catch (Exception e) {
            log.error("Failed to publish CustomerUpdatedEvent", e);
        }
    }
}