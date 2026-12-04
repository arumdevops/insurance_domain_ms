package com.policyflow.policy.domain.repository;

import com.policyflow.policy.domain.model.PolicyVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PolicyVersionRepository extends JpaRepository<PolicyVersion, UUID> {
    List<PolicyVersion> findByPolicy_PolicyIdOrderByVersionNumberDesc(UUID policyId);
    Optional<PolicyVersion> findByPolicy_PolicyIdAndVersionNumber(UUID policyId, Integer versionNumber);

    @Query("SELECT pv FROM PolicyVersion pv WHERE pv.policy.policyId = :policyId AND :date >= pv.effectiveFrom AND (pv.effectiveTo IS NULL OR :date <= pv.effectiveTo)")
    Optional<PolicyVersion> findByPolicyIdAndDate(@Param("policyId") UUID policyId, @Param("date") java.time.LocalDate date);
}