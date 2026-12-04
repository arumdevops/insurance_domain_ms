package com.policyflow.customerservice.application.service;

import com.policyflow.customerservice.infrastructure.web.CorrelationIdFilter;
import com.policyflow.customerservice.application.dto.CustomerDto;
import com.policyflow.customerservice.domain.event.CustomerCreatedEvent;
import com.policyflow.customerservice.domain.event.CustomerUpdatedEvent;
import com.policyflow.customerservice.domain.model.Customer;
import com.policyflow.customerservice.domain.repository.CustomerRepository;
import com.policyflow.customerservice.infrastructure.kafka.CustomerEventPublisher;
import com.policyflow.customerservice.application.mapper.CustomerMapper;
import lombok.RequiredArgsConstructor;
import org.mapstruct.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;
    private final CustomerEventPublisher customerEventPublisher;

    public CustomerDto createCustomer(CustomerDto customerDto) {
        Customer customer = customerMapper.toEntity(customerDto);
        Customer savedCustomer = customerRepository.save(customer);
        // Publish event
        CustomerCreatedEvent event = CustomerCreatedEvent.from(savedCustomer, CorrelationIdFilter.current());
        customerEventPublisher.publishCustomerCreated(event);
        return customerMapper.toDto(savedCustomer);
    }

    public Optional<CustomerDto> getCustomerById(UUID customerId) {
        return customerRepository.findById(customerId)
                .map(customerMapper::toDto);
    }

    public Optional<CustomerDto> getCustomerByEmail(String email) {
        return customerRepository.findByEmail(email)
                .map(customerMapper::toDto);
    }

    @Transactional
    public Optional<CustomerDto> updateCustomer(UUID customerId, CustomerDto customerDto) {
        return customerRepository.findById(customerId)
                .map(existingCustomer -> {
                    // Update fields
                    existingCustomer.setFirstName(customerDto.getFirstName());
                    existingCustomer.setLastName(customerDto.getLastName());
                    existingCustomer.setEmail(customerDto.getEmail());
                    existingCustomer.setPhone(customerDto.getPhone());
                    existingCustomer.setDateOfBirth(customerDto.getDateOfBirth());
                    existingCustomer.setAddressJson(customerDto.getAddressJson());

                    Customer updated = customerRepository.save(existingCustomer);
                    // Publish event
                    CustomerUpdatedEvent event = CustomerUpdatedEvent.from(updated, CorrelationIdFilter.current());
                    customerEventPublisher.publishCustomerUpdated(event);
                    return customerMapper.toDto(updated);
                });
    }
}
