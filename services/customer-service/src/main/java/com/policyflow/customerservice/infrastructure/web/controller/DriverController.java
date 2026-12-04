package com.policyflow.customerservice.infrastructure.web.controller;

import com.policyflow.customerservice.application.dto.DriverDto;
import com.policyflow.customerservice.application.service.DriverService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/customers/{customerId}/drivers")
@RequiredArgsConstructor
public class DriverController {

    private final DriverService driverService;

    @PostMapping
    public ResponseEntity<DriverDto> createDriver(@PathVariable UUID customerId,
                                                  @Valid @RequestBody DriverDto driverDto) {
        // Ensure the driverDto has the customerId from path
        driverDto.setCustomerId(customerId);
        DriverDto createdDriver = driverService.createDriver(driverDto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(createdDriver);
    }

    @GetMapping("/{driverId}")
    public ResponseEntity<DriverDto> getDriverById(@PathVariable UUID driverId) {
        return driverService.getDriverById(driverId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/license/{licenseNumber}")
    public ResponseEntity<DriverDto> getDriverByLicenseNumber(@PathVariable String licenseNumber) {
        return driverService.getDriverByLicenseNumber(licenseNumber)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<List<DriverDto>> getDriversByCustomerId(@PathVariable UUID customerId) {
        List<DriverDto> drivers = driverService.getDriversByCustomerId(customerId);
        return ResponseEntity.ok(drivers);
    }

    @PutMapping("/{driverId}")
    public ResponseEntity<DriverDto> updateDriver(@PathVariable UUID driverId,
                                                  @Valid @RequestBody DriverDto driverDto) {
        return driverService.updateDriver(driverId, driverDto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}