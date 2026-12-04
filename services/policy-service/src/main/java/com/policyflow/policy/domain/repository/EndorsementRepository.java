package com.policyflow.policy.domain.repository;

import com.policyflow.policy.domain.model.Endorsement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EndorsementRepository extends JpaRepository<Endorsement, UUID> {
    List<Endorsement> findByPolicyId(UUID policyId);
    List<Endorsement> findByVersionId(UUID versionId);
}