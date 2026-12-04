package com.policyflow.customerservice.domain.repository;

import com.policyflow.customerservice.domain.model.Driver;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface DriverRepository extends JpaRepository<Driver, UUID> {
    List<Driver> findByCustomer_CustomerId(UUID customerId);
    Optional<Driver> findByLicenseNumber(String licenseNumber);
}