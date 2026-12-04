package com.policyflow.customerservice.application.dto;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.Year;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class VehicleDto {

    private UUID vehicleId;

    @NotBlank(message = "VIN is required")
    @Size(min = 17, max = 17, message = "VIN must be exactly 17 characters")
    private String vin;

    @NotBlank(message = "Make is required")
    @Size(max = 50, message = "Make must not exceed 50 characters")
    private String make;

    @NotBlank(message = "Model is required")
    @Size(max = 50, message = "Model must not exceed 50 characters")
    private String model;

    @NotNull(message = "Year is required")
    @jakarta.validation.constraints.Min(value = 1900, message = "Year must be at least 1900")
    @jakarta.validation.constraints.Max(value = 2030, message = "Year must not exceed 2030")
    private Integer year;

    @Size(max = 20, message = "Registration number must not exceed 20 characters")
    private String registrationNumber;

    private UUID customerId;
}