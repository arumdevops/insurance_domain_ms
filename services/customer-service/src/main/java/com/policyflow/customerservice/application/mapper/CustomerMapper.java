package com.policyflow.customerservice.application.mapper;

import com.policyflow.customerservice.application.dto.CustomerDto;
import com.policyflow.customerservice.domain.model.Customer;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface CustomerMapper {

    CustomerDto toDto(Customer customer);

    Customer toEntity(CustomerDto dto);
}