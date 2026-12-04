package com.policyflow.rating.application.service;

import com.policyflow.rating.application.dto.QuoteEvaluationRequest;
import com.policyflow.rating.application.dto.QuoteEvaluationResult;
import com.policyflow.rating.domain.model.Rule;
import com.policyflow.rating.domain.model.Rule.RuleType;
import com.policyflow.rating.domain.model.RuleVersion;
import com.policyflow.rating.domain.repository.RuleRepository;
import com.policyflow.rating.domain.repository.RuleExecutionRepository;
import com.policyflow.rating.domain.repository.RuleVersionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
class RuleEngineServiceTest {

    @Mock
    private RuleRepository ruleRepository;

    @Mock
    private RuleVersionRepository ruleVersionRepository;

    @Mock
    private RuleExecutionRepository ruleExecutionRepository;

    @InjectMocks
    private RuleEngineService ruleEngineService;

    private UUID ruleId;
    private UUID quoteId;
    private Rule rule;
    private RuleVersion ruleVersion;

    @BeforeEach
    void setUp() {
        ruleId = UUID.randomUUID();
        quoteId = UUID.randomUUID();

        rule = new Rule();
        rule.setRuleId(ruleId);
        rule.setRuleCode("DRIVER_AGE_UNDER_18");
        rule.setDescription("Driver under 18 is ineligible");
        rule.setRuleType(RuleType.ELIGIBILITY);
        rule.setConditionExpression("driver.age < 18");
        rule.setActionExpression("REJECT");
        rule.setPriority(0);
        rule.setIsActive(true);

        ruleVersion = new RuleVersion();
        ruleVersion.setVersionId(UUID.randomUUID());
        ruleVersion.setRule(rule);
        ruleVersion.setVersionNumber(1);
        ruleVersion.setConditionExpression("driver.age < 18");
        ruleVersion.setActionExpression("REJECT");
    }

    @Test
    void testEvaluateQuoteIneligible() {
        // Arrange
        when(ruleRepository.findByIsActive(true)).thenReturn(java.util.List.of(rule));
        when(ruleVersionRepository.findByRuleIdOrderByVersionNumberDesc(ruleId))
                .thenReturn(java.util.List.of(ruleVersion));

        Map<String, Object> attributes = new HashMap<>();
        attributes.put("driver.age", 17);

        // Act
        QuoteEvaluationResult result = ruleEngineService.evaluateQuote(quoteId, attributes);

        // Assert
        assertFalse(result.isEligible());
        assertEquals("REJECT", result.getDecision());
        assertEquals(BigDecimal.ONE, result.getPremiumAdjustmentFactor());
    }

    @Test
    void testEvaluateQuoteEligible() {
        // Arrange
        when(ruleRepository.findByIsActive(true)).thenReturn(java.util.List.of(rule));
        when(ruleVersionRepository.findByRuleIdOrderByVersionNumberDesc(ruleId))
                .thenReturn(java.util.List.of(ruleVersion));

        Map<String, Object> attributes = new HashMap<>();
        attributes.put("driver.age", 25);

        // Act
        QuoteEvaluationResult result = ruleEngineService.evaluateQuote(quoteId, attributes);

        // Assert
        assertTrue(result.isEligible());
        assertEquals("APPROVE", result.getDecision());
        assertEquals(BigDecimal.ONE, result.getPremiumAdjustmentFactor());
    }

    @Test
    void testEvaluateQuoteWithPremiumAdjustment() {
        // Arrange
        Rule premiumRule = new Rule();
        premiumRule.setRuleId(UUID.randomUUID());
        premiumRule.setRuleCode("YOUNG_DRIVER_SURCHARGE");
        premiumRule.setDescription("Driver under 25 gets a 25% surcharge");
        premiumRule.setRuleType(RuleType.PREMIUM_ADJUSTMENT);
        premiumRule.setConditionExpression("driver.age < 25");
        premiumRule.setActionExpression("premium * 1.25");
        premiumRule.setPriority(1);
        premiumRule.setIsActive(true);

        RuleVersion premiumVersion = new RuleVersion();
        premiumVersion.setVersionId(UUID.randomUUID());
        premiumVersion.setRule(premiumRule);
        premiumVersion.setVersionNumber(1);
        premiumVersion.setConditionExpression("driver.age < 25");
        premiumVersion.setActionExpression("premium * 1.25");

        when(ruleRepository.findByIsActive(true)).thenReturn(java.util.List.of(rule, premiumRule));
        when(ruleVersionRepository.findByRuleIdOrderByVersionNumberDesc(ruleId))
                .thenReturn(java.util.List.of(ruleVersion));
        when(ruleVersionRepository.findByRuleIdOrderByVersionNumberDesc(premiumRule.getRuleId()))
                .thenReturn(java.util.List.of(premiumVersion));

        Map<String, Object> attributes = new HashMap<>();
        attributes.put("driver.age", 20);

        // Act
        QuoteEvaluationResult result = ruleEngineService.evaluateQuote(quoteId, attributes);

        // Assert
        // The eligibility rule (driver.age < 18) is false (20 >= 18) so eligible.
        // The premium adjustment rule (driver.age < 25) is true, so premium * 1.25.
        assertTrue(result.isEligible());
        assertEquals("APPROVE", result.getDecision());
        assertEquals(new BigDecimal("1.25"), result.getPremiumAdjustmentFactor());
    }
}