package com.policyflow.customerservice.application.mapper;

import com.policyflow.customerservice.application.dto.VehicleDto;
import com.policyflow.customerservice.domain.model.Vehicle;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface VehicleMapper {

    @Mapping(source = "customer.customerId", target = "customerId")
    VehicleDto toDto(Vehicle vehicle);

    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Vehicle toEntity(VehicleDto dto);
}