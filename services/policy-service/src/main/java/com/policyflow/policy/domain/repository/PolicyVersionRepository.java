package com.policyflow.policy.domain.repository;

import com.policyflow.policy.domain.model.PolicyVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PolicyVersionRepository extends JpaRepository<PolicyVersion, UUID> {
    List<PolicyVersion> findByPolicyIdOrderByVersionNumberDesc(UUID policyId);
    Optional<PolicyVersion> findByPolicyIdAndVersionNumber(UUID policyId, Integer versionNumber);

    @Query("SELECT pv FROM PolicyVersion pv WHERE pv.policy.id = :policyId AND :date >= pv.effectiveFrom AND (pv.effectiveTo IS NULL OR :date < pv.effectiveTo)")
    Optional<PolicyVersion> findByPolicyIdAndDate(UUID policyId, java.time.LocalDate date);
}