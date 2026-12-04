package com.policyflow.customerservice.application.service;

import com.policyflow.customerservice.application.dto.CustomerDto;
import com.policyflow.customerservice.domain.model.Customer;
import com.policyflow.customerservice.domain.repository.CustomerRepository;
import com.policyflow.customerservice.infrastructure.kafka.CustomerEventPublisher;
import com.policyflow.customerservice.application.mapper.CustomerMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CustomerMapper customerMapper;

    @Mock
    private CustomerEventPublisher customerEventPublisher;

    @InjectMocks
    private CustomerService customerService;

    private CustomerDto customerDto;
    private Customer customer;
    private UUID customerId;

    @BeforeEach
    void setUp() {
        customerId = UUID.randomUUID();
        customerDto = new CustomerDto();
        customerDto.setCustomerId(customerId);
        customerDto.setFirstName("John");
        customerDto.setLastName("Doe");
        customerDto.setEmail("john.doe@example.com");
        customerDto.setPhone("1234567890");

        customer = new Customer();
        customer.setCustomerId(customerId);
        customer.setFirstName("John");
        customer.setLastName("Doe");
        customer.setEmail("john.doe@example.com");
        customer.setPhone("1234567890");
    }

    @Test
    void testCreateCustomer() {
        // Arrange
        when(customerMapper.toEntity(customerDto)).thenReturn(customer);
        when(customerRepository.save(any(Customer.class))).thenReturn(customer);
        when(customerMapper.toDto(customer)).thenReturn(customerDto);

        // Act
        CustomerDto result = customerService.createCustomer(customerDto);

        // Assert
        assertNotNull(result);
        assertEquals(customerId, result.getCustomerId());
        assertEquals("John", result.getFirstName());
        assertEquals("Doe", result.getLastName());
        assertEquals("john.doe@example.com", result.getEmail());

        // Verify interactions
        verify(customerMapper).toEntity(customerDto);
        verify(customerRepository).save(customer);
        verify(customerMapper).toDto(customer);
        verify(customerEventPublisher).publishCustomerCreated(any());
    }

    @Test
    void testGetCustomerById() {
        // Arrange
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(customerMapper.toDto(customer)).thenReturn(customerDto);

        // Act
        Optional<CustomerDto> result = customerService.getCustomerById(customerId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(customerId, result.get().getCustomerId());
        assertEquals("John", result.get().getFirstName());
        assertEquals("Doe", result.get().getLastName());
        assertEquals("john.doe@example.com", result.get().getEmail());

        // Verify interactions
        verify(customerRepository).findById(customerId);
        verify(customerMapper).toDto(customer);
    }

    @Test
    void testGetCustomerByIdNotFound() {
        // Arrange
        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

        // Act
        Optional<CustomerDto> result = customerService.getCustomerById(customerId);

        // Assert
        assertTrue(result.isEmpty());
        verify(customerRepository).findById(customerId);
    }

    @Test
    void testUpdateCustomer() {
        // Arrange
        CustomerDto updatedDto = new CustomerDto();
        updatedDto.setCustomerId(customerId);
        updatedDto.setFirstName("Jane");
        updatedDto.setLastName("Smith");
        updatedDto.setEmail("jane.smith@example.com");
        updatedDto.setPhone("0987654321");

        Customer updatedCustomer = new Customer();
        updatedCustomer.setCustomerId(customerId);
        updatedCustomer.setFirstName("Jane");
        updatedCustomer.setLastName("Smith");
        updatedCustomer.setEmail("jane.smith@example.com");
        updatedCustomer.setPhone("0987654321");

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(customerRepository.save(any(Customer.class))).thenReturn(updatedCustomer);
        when(customerMapper.toDto(updatedCustomer)).thenReturn(updatedDto);

        // Act
        Optional<CustomerDto> result = customerService.updateCustomer(customerId, updatedDto);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(customerId, result.get().getCustomerId());
        assertEquals("Jane", result.get().getFirstName());
        assertEquals("Smith", result.get().getLastName());
        assertEquals("jane.smith@example.com", result.get().getEmail());
        assertEquals("0987654321", result.get().getPhone());

        // Verify interactions
        verify(customerRepository).findById(customerId);
        verify(customerRepository).save(any(Customer.class));
        verify(customerMapper).toDto(any(Customer.class));
        verify(customerEventPublisher).publishCustomerUpdated(any());
    }

    @Test
    void testUpdateCustomerNotFound() {
        // Arrange
        CustomerDto customerDto = new CustomerDto();
        customerDto.setCustomerId(UUID.randomUUID());

        when(customerRepository.findById(any(UUID.class))).thenReturn(Optional.empty());

        // Act
        Optional<CustomerDto> result = customerService.updateCustomer(UUID.randomUUID(), customerDto);

        // Assert
        assertTrue(result.isEmpty());
        verify(customerRepository).findById(any(UUID.class));
        verify(customerRepository, never()).save(any(Customer.class));
    }
}