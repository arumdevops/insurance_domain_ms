package com.policyflow.rating.domain.repository;

import com.policyflow.rating.domain.model.RuleExecution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RuleExecutionRepository extends JpaRepository<RuleExecution, UUID> {
    List<RuleExecution> findByRule_RuleId(UUID ruleId);
    List<RuleExecution> findByContextTypeAndContextId(String contextType, UUID contextId);
}