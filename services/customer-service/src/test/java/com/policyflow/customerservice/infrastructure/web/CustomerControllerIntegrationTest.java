package com.policyflow.customerservice.infrastructure.web;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.policyflow.customerservice.application.dto.CustomerDto;
import com.policyflow.customerservice.domain.model.Customer;
import com.policyflow.customerservice.infrastructure.web.controller.CustomerController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.testcontainers.containers.PostgreSQLContainer;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class CustomerControllerIntegrationTest {

    static final PostgreSQLContainer<?> postgreSQLContainer = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("policyflow-test")
            .withUsername("test")
            .withPassword("test");

    static {
        postgreSQLContainer.start();
    }

    @DynamicPropertySource
    static void postgresqlProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgreSQLContainer::getJdbcUrl);
        registry.add("spring.datasource.username", postgreSQLContainer::getUsername);
        registry.add("spring.datasource.password", postgreSQLContainer::getPassword);
    }

    @Autowired
    private CustomerController customerController;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(customerController).build();
    }

    @Test
    void testCreateCustomer() throws Exception {
        // Arrange
        CustomerDto customerDto = new CustomerDto();
        customerDto.setFirstName("John");
        customerDto.setLastName("Doe");
        customerDto.setEmail("john.doe@example.com");
        customerDto.setPhone("1234567890");

        // Act & Assert
        mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(customerDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.lastName").value("Doe"))
                .andExpect(jsonPath("$.email").value("john.doe@example.com"));
    }

    @Test
    void testGetCustomerById() throws Exception {
        // Arrange - first create a customer
        CustomerDto createDto = new CustomerDto();
        createDto.setFirstName("Jane");
        createDto.setLastName("Smith");
        createDto.setEmail("jane.smith@example.com");
        createDto.setPhone("0987654321");

        String createResponse = mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        CustomerDto createdCustomer = objectMapper.readValue(createResponse, CustomerDto.class);
        UUID customerId = createdCustomer.getCustomerId();

        // Act & Assert
        mockMvc.perform(get("/api/v1/customers/{customerId}", customerId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Jane"))
                .andExpect(jsonPath("$.lastName").value("Smith"))
                .andExpect(jsonPath("$.email").value("jane.smith@example.com"));
    }

    @Test
    void testUpdateCustomer() throws Exception {
        // Arrange - first create a customer
        CustomerDto createDto = new CustomerDto();
        createDto.setFirstName("Bob");
        createDto.setLastName("Builder");
        createDto.setEmail("bob.builder@example.com");
        createDto.setPhone("1112223333");

        String createResponse = mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        CustomerDto createdCustomer = objectMapper.readValue(createResponse, CustomerDto.class);
        UUID customerId = createdCustomer.getCustomerId();

        // Update the customer
        CustomerDto updateDto = new CustomerDto();
        updateDto.setCustomerId(customerId);
        updateDto.setFirstName("Robert");
        updateDto.setLastName("Builder");
        updateDto.setEmail("robert.builder@example.com");
        updateDto.setPhone("4445556666");

        // Act & Assert
        mockMvc.perform(put("/api/v1/customers/{customerId}", customerId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Robert"))
                .andExpect(jsonPath("$.lastName").value("Builder"))
                .andExpect(jsonPath("$.email").value("robert.builder@example.com"))
                .andExpect(jsonPath("$.phone").value("4445556666"));
    }

    @Test
    void testGetCustomerByEmail() throws Exception {
        // Arrange - first create a customer
        CustomerDto createDto = new CustomerDto();
        createDto.setFirstName("Alice");
        createDto.setLastName("Cooper");
        createDto.setEmail("alice.cooper@example.com");
        createDto.setPhone("7778889999");

        String createResponse = mockMvc.perform(post("/api/v1/customers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDto)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();

        CustomerDto createdCustomer = objectMapper.readValue(createResponse, CustomerDto.class);

        // Act & Assert
        mockMvc.perform(get("/api/v1/customers/email/{email}", "alice.cooper@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Alice"))
                .andExpect(jsonPath("$.lastName").value("Cooper"))
                .andExpect(jsonPath("$.email").value("alice.cooper@example.com"));
    }

    @Test
    void testGetCustomerByIdNotFound() throws Exception {
        UUID randomId = UUID.randomUUID();

        // Act & Assert
        mockMvc.perform(get("/api/v1/customers/{customerId}", randomId))
                .andExpect(status().isNotFound());
    }
}