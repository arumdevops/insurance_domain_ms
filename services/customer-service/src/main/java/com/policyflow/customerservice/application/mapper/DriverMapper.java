package com.policyflow.customerservice.application.mapper;

import com.policyflow.customerservice.application.dto.DriverDto;
import com.policyflow.customerservice.domain.model.Driver;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface DriverMapper {

    @Mapping(source = "customer.customerId", target = "customerId")
    DriverDto toDto(Driver driver);

    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Driver toEntity(DriverDto dto);
}