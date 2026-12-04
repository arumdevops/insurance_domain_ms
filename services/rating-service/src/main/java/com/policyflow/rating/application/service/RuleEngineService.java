package com.policyflow.rating.application.service;

import com.policyflow.rating.application.dto.RuleExecutionDto;
import com.policyflow.rating.application.mapper.RuleExecutionMapper;
import com.policyflow.rating.domain.model.Rule;
import com.policyflow.rating.domain.model.RuleExecution;
import com.policyflow.rating.domain.model.RuleExecution.RuleEvaluationResult;
import com.policyflow.rating.domain.model.RuleVersion;
import com.policyflow.rating.domain.repository.RuleExecutionRepository;
import com.policyflow.rating.domain.repository.RuleRepository;
import com.policyflow.rating.domain.repository.RuleVersionRepository;
import lombok.RequiredArgsConstructor;
import org.mapstruct.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RuleEngineService {

    private final RuleRepository ruleRepository;
    private final RuleVersionRepository ruleVersionRepository;
    private final RuleExecutionRepository ruleExecutionRepository;
    private final RuleExecutionMapper ruleExecutionMapper;

    /**
     * Evaluate active rules for a given context.
     * @param contextType e.g., "QUOTE", "POLICY", "CLAIM"
     * @param contextId the ID of the quote/policy/claim
     * @param contextAttributes a map of attribute names to values for expression evaluation
     * @return list of rule execution results
     */
    @Transactional
    public List<RuleExecutionDto> evaluateRules(String contextType, UUID contextId, Map<String, Object> contextAttributes) {
        // Get all active rules ordered by priority (lower first)
        List<Rule> activeRules = ruleRepository.findByIsActive(true);
        activeRules.sort((r1, r2) -> Integer.compare(r1.getPriority(), r2.getPriority()));

        return activeRules.stream()
                .map(rule -> {
                    // Get the active version of the rule (for simplicity, we use the latest version)
                    RuleVersion ruleVersion = ruleVersionRepository.findByRule_RuleIdOrderByVersionNumberDesc(rule.getRuleId())
                            .stream()
                            .findFirst()
                            .orElse(null);

                    // Evaluate the condition
                    boolean conditionResult = evaluateCondition(
                            ruleVersion != null ? ruleVersion.getConditionExpression() : rule.getConditionExpression(),
                            contextAttributes);

                    // Determine the action
                    RuleEvaluationResult result;
                    BigDecimal premiumAdjustmentFactor = BigDecimal.ONE; // default no change

                    switch (rule.getType()) {
                        case ELIGIBILITY:
                            if (conditionResult) {
                                // If condition is true, then based on action expression
                                String action = rule.getActionExpression();
                                if ("REJECT".equalsIgnoreCase(action)) {
                                    result = RuleEvaluationResult.INELIGIBLE;
                                } else if ("APPROVE".equalsIgnoreCase(action)) {
                                    result = RuleEvaluationResult.ELIGIBLE;
                                } else {
                                    result = RuleEvaluationResult.ELIGIBLE; // default
                                }
                            } else {
                                result = RuleEvaluationResult.ELIGIBLE; // condition false => eligible
                            }
                            break;
                        case UNDERWRITING:
                            if (conditionResult) {
                                result = RuleEvaluationResult.REFER_TO_UNDERWRITER;
                            } else {
                                result = RuleEvaluationResult.ELIGIBLE;
                            }
                            break;
                        case PREMIUM_ADJUSTMENT:
                            if (conditionResult) {
                                result = RuleEvaluationResult.PREMIUM_ADJUSTED;
                                // Try to parse a factor from actionExpression like "premium * 1.25"
                                String action = rule.getActionExpression();
                                if (action.contains("*")) {
                                    String[] parts = action.split("\\*");
                                    if (parts.length == 2) {
                                        try {
                                            double factor = Double.parseDouble(parts[1].trim());
                                            premiumAdjustmentFactor = BigDecimal.valueOf(factor);
                                        } catch (NumberFormatException e) {
                                            // keep default
                                        }
                                    }
                                }
                            } else {
                                result = RuleEvaluationResult.ELIGIBLE;
                            }
                            break;
                        case SURCHARGE:
                            if (conditionResult) {
                                result = RuleEvaluationResult.PREMIUM_ADJUSTED;
                                // Similar to PREMIUM_ADJUSTMENT but could be additive? We'll treat as multiplicative for simplicity.
                                String action = rule.getActionExpression();
                                if (action.contains("*")) {
                                    String[] parts = action.split("\\*");
                                    if (parts.length == 2) {
                                        try {
                                            double factor = Double.parseDouble(parts[1].trim());
                                            premiumAdjustmentFactor = BigDecimal.valueOf(factor);
                                        } catch (NumberFormatException e) {
                                            // keep default
                                        }
                                    }
                                }
                            } else {
                                result = RuleEvaluationResult.ELIGIBLE;
                            }
                            break;
                        default:
                            result = RuleEvaluationResult.ELIGIBLE;
                    }

                    // Persist the execution
                    RuleExecution execution = new RuleExecution();
                    execution.setRule(rule);
                    execution.setRuleVersion(ruleVersion);
                    execution.setEvaluationResult(result);
                    execution.setPremiumAdjustmentFactor(premiumAdjustmentFactor);
                    execution.setContextType(contextType);
                    execution.setContextId(contextId);
                    // evaluatedAt will be set by @PrePersist

                    RuleExecution saved = ruleExecutionRepository.save(execution);

                    return ruleExecutionMapper.toDto(saved);
                })
                .collect(Collectors.toList());
    }

    /**
     * Simple expression evaluator for demonstration.
     * Supports comparisons: <, >, <=, >=, ==, !=
     * and logical AND/OR? We'll just do single expression for simplicity.
     * Replaces placeholders like driver.age with values from contextAttributes.
     * Expected format: "driver.age < 18"
     *
     * @param expression the condition expression
     * @param contextAttributes map of attribute names to values
     */
    private boolean evaluateCondition(String expression, Map<String, Object> contextAttributes) {
        // Replace placeholders with actual values
        String exp = expression;
        for (Map.Entry<String, Object> entry : contextAttributes.entrySet()) {
            exp = exp.replace(entry.getKey(), entry.getValue().toString());
        }
        // Now exp should be something like "25 < 18"
        // We'll split by the operator
        // This is a very simplistic implementation for demo purposes only.
        // In a real system, use a proper expression language like SpEL or MVEL.
        try {
            // Remove spaces
            exp = exp.replaceAll("\\s+", "");
            // Find operator
            if (exp.contains("<=")) {
                String[] parts = exp.split("<=");
                double left = Double.parseDouble(parts[0]);
                double right = Double.parseDouble(parts[1]);
                return left <= right;
            } else if (exp.contains(">=")) {
                String[] parts = exp.split(">=");
                double left = Double.parseDouble(parts[0]);
                double right = Double.parseDouble(parts[1]);
                return left >= right;
            } else if (exp.contains("<")) {
                String[] parts = exp.split("<");
                double left = Double.parseDouble(parts[0]);
                double right = Double.parseDouble(parts[1]);
                return left < right;
            } else if (exp.contains(">")) {
                String[] parts = exp.split(">");
                double left = Double.parseDouble(parts[0]);
                double right = Double.parseDouble(parts[1]);
                return left > right;
            } else if (exp.contains("==")) {
                String[] parts = exp.split("==");
                double left = Double.parseDouble(parts[0]);
                double right = Double.parseDouble(parts[1]);
                return left == right;
            } else if (exp.contains("!=")) {
                String[] parts = exp.split("!=");
                double left = Double.parseDouble(parts[0]);
                double right = Double.parseDouble(parts[1]);
                return left != right;
            } else {
                // If no operator, treat as boolean?
                return Boolean.parseBoolean(exp);
            }
        } catch (Exception e) {
            // If evaluation fails, assume false (safe side)
            return false;
        }
    }

    /**
     * Convenience method for quote eligibility and premium calculation.
     * Returns a decision and premium adjustment factor.
     */
    public QuoteEvaluationResult evaluateQuote(UUID quoteId, Map<String, Object> quoteAttributes) {
        List<RuleExecutionDto> executions = evaluateRules("QUOTE", quoteId, quoteAttributes);
        boolean eligible = true;
        BigDecimal premiumFactor = BigDecimal.ONE;
        RuleExecutionDto lastReferral = null;

        for (RuleExecutionDto exec : executions) {
            if (exec.getEvaluationResult().equalsIgnoreCase("INELIGIBLE")) {
                eligible = false;
                break; // ineligible overrides everything
            } else if ("REFER_TO_UNDERWRITER".equalsIgnoreCase(exec.getEvaluationResult())) {
                lastReferral = exec; // keep track but continue
            } else if ("PREMIUM_ADJUSTED".equalsIgnoreCase(exec.getEvaluationResult())) {
                if (exec.getPremiumAdjustmentFactor() != null) {
                    premiumFactor = premiumFactor.multiply(exec.getPremiumAdjustmentFactor());
                }
            }
            // ELIGIBLE does nothing
        }

        String decision;
        if (!eligible) {
            decision = "REJECT";
        } else if (lastReferral != null) {
            decision = "REFER_TO_UNDERWRITER";
        } else {
            decision = "APPROVE";
        }

        return new QuoteEvaluationResult(decision, premiumFactor);
    }

    public static class QuoteEvaluationResult {
        private final String decision;
        private final BigDecimal premiumAdjustmentFactor;

        public QuoteEvaluationResult(String decision, BigDecimal premiumAdjustmentFactor) {
            this.decision = decision;
            this.premiumAdjustmentFactor = premiumAdjustmentFactor;
        }

        public String getDecision() {
            return decision;
        }

        public BigDecimal getPremiumAdjustmentFactor() {
            return premiumAdjustmentFactor;
        }
    }
}