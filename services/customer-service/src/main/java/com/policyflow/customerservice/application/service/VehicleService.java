package com.policyflow.customerservice.application.service;

import com.policyflow.customerservice.application.dto.VehicleDto;
import com.policyflow.customerservice.domain.model.Vehicle;
import com.policyflow.customerservice.domain.repository.VehicleRepository;
import com.policyflow.customerservice.application.mapper.VehicleMapper;
import com.policyflow.customerservice.domain.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.mapstruct.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final VehicleMapper vehicleMapper;
    private final CustomerRepository customerRepository;

    public VehicleDto createVehicle(VehicleDto vehicleDto) {
        Vehicle vehicle = vehicleMapper.toEntity(vehicleDto);
        vehicle.setCustomer(customerRepository.getReferenceById(vehicleDto.getCustomerId()));
        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        return vehicleMapper.toDto(savedVehicle);
    }

    public Optional<VehicleDto> getVehicleById(UUID vehicleId) {
        return vehicleRepository.findById(vehicleId)
                .map(vehicleMapper::toDto);
    }

    public Optional<VehicleDto> getVehicleByVin(String vin) {
        return vehicleRepository.findByVin(vin)
                .map(vehicleMapper::toDto);
    }

    public List<VehicleDto> getVehiclesByCustomerId(UUID customerId) {
        return vehicleRepository.findByCustomer_CustomerId(customerId)
                .stream()
                .map(vehicleMapper::toDto)
                .toList();
    }

    @Transactional
    public Optional<VehicleDto> updateVehicle(UUID vehicleId, VehicleDto vehicleDto) {
        return vehicleRepository.findById(vehicleId)
                .map(existingVehicle -> {
                    // Update fields
                    existingVehicle.setVin(vehicleDto.getVin());
                    existingVehicle.setMake(vehicleDto.getMake());
                    existingVehicle.setModel(vehicleDto.getModel());
                    existingVehicle.setYear(vehicleDto.getYear());
                    existingVehicle.setRegistrationNumber(vehicleDto.getRegistrationNumber());
                    existingVehicle.setCustomer(customerRepository.getReferenceById(vehicleDto.getCustomerId()));

                    Vehicle updated = vehicleRepository.save(existingVehicle);
                    return vehicleMapper.toDto(updated);
                });
    }
}
