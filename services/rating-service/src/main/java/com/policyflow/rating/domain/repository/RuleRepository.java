package com.policyflow.rating.domain.repository;

import com.policyflow.rating.domain.model.Rule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RuleRepository extends JpaRepository<Rule, UUID> {
    List<Rule> findByRuleType(Rule.RuleType type);
    List<Rule> findByIsActive(boolean isActive);
    Optional<Rule> findByRuleCode(String ruleCode);
    List<Rule> findByPriorityBetween(int min, int max);
}