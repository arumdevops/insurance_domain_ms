package com.policyflow.customerservice.application.service;

import com.policyflow.customerservice.application.dto.DriverDto;
import com.policyflow.customerservice.domain.model.Driver;
import com.policyflow.customerservice.domain.repository.DriverRepository;
import com.policyflow.customerservice.application.mapper.DriverMapper;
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
public class DriverService {

    private final DriverRepository driverRepository;
    private final DriverMapper driverMapper;
    private final CustomerRepository customerRepository;

    public DriverDto createDriver(DriverDto driverDto) {
        Driver driver = driverMapper.toEntity(driverDto);
        driver.setCustomer(customerRepository.getReferenceById(driverDto.getCustomerId()));
        Driver savedDriver = driverRepository.save(driver);
        return driverMapper.toDto(savedDriver);
    }

    public Optional<DriverDto> getDriverById(UUID driverId) {
        return driverRepository.findById(driverId)
                .map(driverMapper::toDto);
    }

    public Optional<DriverDto> getDriverByLicenseNumber(String licenseNumber) {
        return driverRepository.findByLicenseNumber(licenseNumber)
                .map(driverMapper::toDto);
    }

    public List<DriverDto> getDriversByCustomerId(UUID customerId) {
        return driverRepository.findByCustomer_CustomerId(customerId)
                .stream()
                .map(driverMapper::toDto)
                .toList();
    }

    @Transactional
    public Optional<DriverDto> updateDriver(UUID driverId, DriverDto driverDto) {
        return driverRepository.findById(driverId)
                .map(existingDriver -> {
                    // Update fields
                    existingDriver.setLicenseNumber(driverDto.getLicenseNumber());
                    existingDriver.setLicenseIssueDate(driverDto.getLicenseIssueDate());
                    existingDriver.setDateOfBirth(driverDto.getDateOfBirth());
                    existingDriver.setGender(driverDto.getGender());
                    existingDriver.setMaritalStatus(driverDto.getMaritalStatus());
                    existingDriver.setCustomer(customerRepository.getReferenceById(driverDto.getCustomerId()));

                    Driver updated = driverRepository.save(existingDriver);
                    return driverMapper.toDto(updated);
                });
    }
}
