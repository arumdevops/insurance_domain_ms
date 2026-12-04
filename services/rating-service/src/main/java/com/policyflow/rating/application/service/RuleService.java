package com.policyflow.rating.application.service;

import com.policyflow.rating.application.dto.RuleDto;
import com.policyflow.rating.application.dto.RuleVersionDto;
import com.policyflow.rating.domain.model.Rule;
import com.policyflow.rating.domain.model.RuleVersion;
import com.policyflow.rating.domain.repository.RuleRepository;
import com.policyflow.rating.domain.repository.RuleVersionRepository;
import com.policyflow.rating.application.mapper.RuleMapper;
import com.policyflow.rating.application.mapper.RuleVersionMapper;
import lombok.RequiredArgsConstructor;
import org.mapstruct.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RuleService {

    private final RuleRepository ruleRepository;
    private final RuleVersionRepository ruleVersionRepository;
    private final RuleMapper ruleMapper;
    private final RuleVersionMapper ruleVersionMapper;

    public RuleDto createRule(RuleDto ruleDto) {
        Rule rule = ruleMapper.toEntity(ruleDto);
        Rule savedRule = ruleRepository.save(rule);
        return ruleMapper.toDto(savedRule);
    }

    public Optional<RuleDto> getRuleById(UUID ruleId) {
        return ruleRepository.findById(ruleId)
                .map(ruleMapper::toDto);
    }

    public List<RuleDto> getAllRules() {
        return ruleRepository.findAll()
                .stream()
                .map(ruleMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public Optional<RuleDto> updateRule(UUID ruleId, RuleDto ruleDto) {
        return ruleRepository.findById(ruleId)
                .map(existingRule -> {
                    // Update fields
                    existingRule.setRuleCode(ruleDto.getRuleCode());
                    existingRule.setDescription(ruleDto.getDescription());
                    existingRule.setType(Rule.RuleType.valueOf(ruleDto.getType()));
                    existingRule.setConditionExpression(ruleDto.getConditionExpression());
                    existingRule.setActionExpression(ruleDto.getActionExpression());
                    existingRule.setPriority(ruleDto.getPriority());
                    existingRule.setIsActive(ruleDto.getIsActive());
                    existingRule.setEffectiveFrom(ruleDto.getEffectiveFrom());
                    existingRule.setEffectiveTo(ruleDto.getEffectiveTo());

                    Rule updated = ruleRepository.save(existingRule);
                    return ruleMapper.toDto(updated);
                });
    }

    public void deleteRule(UUID ruleId) {
        ruleRepository.deleteById(ruleId);
    }

    public RuleVersionDto createRuleVersion(UUID ruleId, RuleVersionDto ruleVersionDto) {
        // Ensure the rule exists
        ruleRepository.findById(ruleId)
                .orElseThrow(() -> new IllegalStateException("Rule not found"));

        RuleVersion ruleVersion = ruleVersionMapper.toEntity(ruleVersionDto);
        // Actually, RuleVersion has a rule reference, not ruleId.
        // We need to set the rule. We'll fetch the rule and set it.
        Rule rule = ruleRepository.findById(ruleId)
                .orElseThrow(() -> new IllegalStateException("Rule not found"));
        ruleVersion.setRule(rule);

        RuleVersion saved = ruleVersionRepository.save(ruleVersion);
        return ruleVersionMapper.toDto(saved);
    }

    public List<RuleVersionDto> getRuleVersions(UUID ruleId) {
        return ruleVersionRepository.findByRule_RuleIdOrderByVersionNumberDesc(ruleId)
                .stream()
                .map(ruleVersionMapper::toDto)
                .collect(Collectors.toList());
    }

    public Optional<RuleVersionDto> getRuleVersionById(UUID versionId) {
        return ruleVersionRepository.findById(versionId)
                .map(ruleVersionMapper::toDto);
    }
}