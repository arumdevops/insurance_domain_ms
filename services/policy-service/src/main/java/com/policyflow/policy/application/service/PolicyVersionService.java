package com.policyflow.policy.application.service;

import com.policyflow.policy.application.dto.PolicyVersionDto;
import com.policyflow.policy.domain.event.PolicyVersionCreatedEvent;
import com.policyflow.policy.domain.model.Policy;
import com.policyflow.policy.domain.model.PolicyVersion;
import com.policyflow.policy.domain.repository.PolicyRepository;
import com.policyflow.policy.domain.repository.PolicyVersionRepository;
import com.policyflow.policy.infrastructure.kafka.PolicyEventPublisher;
import lombok.RequiredArgsConstructor;
import org.mapstruct.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PolicyVersionService {

    private final PolicyVersionRepository policyVersionRepository;
    private final PolicyRepository policyRepository;
    private final PolicyVersionMapper policyVersionMapper;
    private final PolicyEventPublisher policyEventPublisher;

    public List<PolicyVersionDto> getPolicyVersionHistory(UUID policyId) {
        return policyVersionRepository.findByPolicyIdOrderByVersionNumberDesc(policyId)
                .stream()
                .map(policyVersionMapper::toDto)
                .collect(Collectors.toList());
    }

    public Optional<PolicyVersionDto> getPolicyVersionById(UUID versionId) {
        return policyVersionRepository.findById(versionId)
                .map(policyVersionMapper::toDto);
    }

    public Optional<PolicyVersionDto> getCurrentPolicyVersion(UUID policyId) {
        return policyVersionRepository.findByPolicyIdOrderByVersionNumberDesc(policyId)
                .stream()
                .findFirst()
                .map(policyVersionMapper::toDto);
    }

    public Optional<PolicyVersionDto> getPolicyVersionAsOfDate(UUID policyId, LocalDate date) {
        return policyVersionRepository.findByPolicyIdAndDate(policyId, date)
                .map(policyVersionMapper::toDto);
    }

    @Transactional
    public PolicyVersionDto createNewVersion(UUID policyId, PolicyVersionDto policyVersionDto) {
        // This method is typically called when creating an endorsement
        // We set the effectiveTo of the current version to the day before the new effective date
        // and then create a new version with the new effective date.

        // Get the current version
        PolicyVersion currentVersion = policyVersionRepository.findByPolicyIdOrderByVersionNumberDesc(policyId)
                .stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No current version found for policy"));

        // Set the effectiveTo of the current version to the day before the new effective date
        LocalDate newEffectiveDate = policyVersionDto.getEffectiveFrom();
        currentVersion.setEffectiveTo(newEffectiveDate.minusDays(1));
        policyVersionRepository.save(currentVersion);

        // Create the new version
        PolicyVersion newVersion = policyVersionMapper.toEntity(policyVersionDto);
        // Set the policy reference using the policyId from the DTO
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new IllegalStateException("Policy not found"));
        newVersion.setPolicy(policy);

        PolicyVersion savedVersion = policyVersionRepository.save(newVersion);
        // Publish event
        PolicyVersionCreatedEvent event = PolicyVersionCreatedEvent.from(savedVersion, UUID.randomUUID());
        policyEventPublisher.publishPolicyVersionCreated(event);
        return policyVersionMapper.toDto(savedVersion);
    }
}