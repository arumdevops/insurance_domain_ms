package com.policyflow.policy.domain.repository;

import com.policyflow.policy.domain.model.Endorsement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface EndorsementRepository extends JpaRepository<Endorsement, UUID> {
}
