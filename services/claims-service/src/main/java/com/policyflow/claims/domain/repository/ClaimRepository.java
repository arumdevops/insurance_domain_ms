package com.policyflow.claims.domain.repository;

import com.policyflow.claims.domain.model.Claim;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ClaimRepository extends JpaRepository<Claim, UUID> {
    List<Claim> findByPolicyId(UUID policyId);
    List<Claim> findByCustomerId(UUID customerId);
    List<Claim> findByStatus(Claim.ClaimStatus status);
    Optional<Claim> findByClaimId(UUID claimId);
}