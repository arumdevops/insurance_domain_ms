package com.policyflow.policy.infrastructure.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PolicyEventConsumer {

    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "customer.events", groupId = "policy-service-customer-sync")
    public void consumeCustomerEvent(ConsumerRecord<String, String> record) {
        try {
            MDC.put("correlationId", objectMapper.readTree(record.value()).path("correlationId").asText(""));
            log.info("Received customer event for customerId {}", record.key());
        } catch (Exception e) {
            log.error("Failed to read customer event for customerId {}", record.key(), e);
        } finally {
            MDC.remove("correlationId");
        }
    }
}
