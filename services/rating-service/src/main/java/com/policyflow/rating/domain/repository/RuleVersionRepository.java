package com.policyflow.rating.domain.repository;

import com.policyflow.rating.domain.model.RuleVersion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RuleVersionRepository extends JpaRepository<RuleVersion, UUID> {
    List<RuleVersion> findByRule_RuleIdOrderByVersionNumberDesc(UUID ruleId);
    Optional<RuleVersion> findByRule_RuleIdAndVersionNumber(UUID ruleId, Integer versionNumber);
}