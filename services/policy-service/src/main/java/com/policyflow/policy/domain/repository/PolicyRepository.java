package com.policyflow.policy.domain.repository;

import com.policyflow.policy.domain.model.Policy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PolicyRepository extends JpaRepository<Policy, UUID> {
    List<Policy> findByCustomerId(UUID customerId);
    Optional<Policy> findByPolicyId(UUID policyId);
    List<Policy> findByStatus(Policy.PolicyStatus status);
}