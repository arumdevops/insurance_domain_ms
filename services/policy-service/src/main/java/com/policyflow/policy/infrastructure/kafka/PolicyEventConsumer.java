package com.policyflow.policy.infrastructure.kafka;

import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class PolicyEventConsumer {

    @KafkaListener(topics = "customer.events", groupId = "policy-service-customer-sync")
    public void consumeCustomerEvent(ConsumerRecord<String, String> record) {
        log.info("Received customer event for customerId {}: {}", record.key(), record.value());
    }
}
