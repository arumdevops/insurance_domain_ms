package com.policyflow.customerservice.domain.event;

import com.policyflow.customerservice.domain.model.Customer;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerCreatedEvent {

    private UUID eventId;
    private UUID customerId;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String addressJson;
    private Instant timestamp;
    private UUID correlationId;

    public static CustomerCreatedEvent from(Customer customer, UUID correlationId) {
        return CustomerCreatedEvent.builder()
                .eventId(UUID.randomUUID())
                .customerId(customer.getCustomerId())
                .firstName(customer.getFirstName())
                .lastName(customer.getLastName())
                .email(customer.getEmail())
                .phone(customer.getPhone())
                .addressJson(customer.getAddressJson())
                .timestamp(Instant.now())
                .correlationId(correlationId)
                .build();
    }
}
