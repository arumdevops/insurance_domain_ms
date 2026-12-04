package com.policyflow.policy.application.service;

import com.policyflow.policy.application.dto.PolicyDto;
import com.policyflow.policy.domain.event.PolicyActivatedEvent;
import com.policyflow.policy.domain.model.Policy;
import com.policyflow.policy.domain.repository.PolicyRepository;
import com.policyflow.policy.domain.repository.PolicyVersionRepository;
import com.policyflow.policy.infrastructure.kafka.PolicyEventPublisher;
import lombok.RequiredArgsConstructor;
import org.mapstruct.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PolicyService {

    private final PolicyRepository policyRepository;
    private final PolicyVersionRepository policyVersionRepository;
    private final PolicyMapper policyMapper;
    private final PolicyEventPublisher policyEventPublisher;

    public Optional<PolicyDto> getPolicyById(UUID policyId) {
        return policyRepository.findByPolicyId(policyId)
                .map(policyMapper::toDto);
    }

    @Transactional
    public Optional<PolicyDto> activatePolicy(UUID policyId) {
        return policyRepository.findByPolicyId(policyId)
                .map(policy -> {
                    // Check if policy is in BOUND state
                    if (!policy.getStatus().equals(Policy.PolicyStatus.BOUND)) {
                        throw new IllegalStateException("Policy must be in BOUND state to activate");
                    }
                    // Activate the policy
                    policy.setStatus(Policy.PolicyStatus.ACTIVE);
                    Policy updatedPolicy = policyRepository.save(policy);

                    // Update the current version status to ACTIVE
                    // We assume the current version is the one with effectiveTo = null
                    policyVersionRepository.findByPolicyIdOrderByVersionNumberDesc(policy.getPolicyId())
                            .ifPresent(policyVersions -> {
                                if (!policyVersions.isEmpty()) {
                                    PolicyVersion currentVersion = policyVersions.get(0);
                                    currentVersion.setStatus(Policy.PolicyStatus.ACTIVE);
                                    policyVersionRepository.save(currentVersion);
                                }
                            });

                    // Publish event
                    PolicyActivatedEvent event = PolicyActivatedEvent.from(updatedPolicy, UUID.randomUUID());
                    policyEventPublisher.publishPolicyActivated(event);

                    return policyMapper.toDto(updatedPolicy);
                });
    }

    @Transactional
    public Optional<PolicyDto> cancelPolicy(UUID policyId) {
        return policyRepository.findByPolicyId(policyId)
                .map(policy -> {
                    // Allow cancellation from BOUND or ACTIVE state
                    if (policy.getStatus().equals(Policy.PolicyStatus.BOUND) ||
                        policy.getStatus().equals(Policy.PolicyStatus.ACTIVE)) {
                        policy.setStatus(Policy.PolicyStatus.CANCELLED);
                        Policy updatedPolicy = policyRepository.save(policy);

                        // Update the current version status to CANCELLED
                        policyVersionRepository.findByPolicyIdOrderByVersionNumberDesc(policy.getPolicyId())
                                .ifPresent(policyVersions -> {
                                    if (!policyVersions.isEmpty()) {
                                        PolicyVersion currentVersion = policyVersions.get(0);
                                        currentVersion.setStatus(Policy.PolicyStatus.CANCELLED);
                                        policyVersionRepository.save(currentVersion);
                                    }
                                });

                        return policyMapper.toDto(updatedPolicy);
                    } else {
                        throw new IllegalStateException("Policy cannot be cancelled in current state: " + policy.getStatus());
                    }
                });
    }

    @Transactional
    public Optional<PolicyDto> renewPolicy(UUID policyId) {
        return policyRepository.findByPolicyId(policyId)
                .map(policy -> {
                    // Allow renewal only from ACTIVE or EXPIRED? Actually, we renew before expiration.
                    // For simplicity, we allow renewal from ACTIVE.
                    if (!policy.getStatus().equals(Policy.PolicyStatus.ACTIVE)) {
                        throw new IllegalStateException("Policy must be in ACTIVE state to renew");
                    }
                    // Create a new policy for the renewal
                    Policy newPolicy = new Policy();
                    newPolicy.setCustomerId(policy.getCustomerId());
                    newPolicy.setStatus(Policy.PolicyStatus.BOUND); // New policy starts as BOUND
                    Policy savedNewPolicy = policyRepository.save(newPolicy);

                    // We need to get the current version of the old policy to create a new version for the new policy
                    // For simplicity, we copy the current version's premium and effective dates?
                    // In reality, we would call the rating service to get a new premium and set new effective dates.
                    // But for demonstration, we'll copy the current version and adjust the effective dates.

                    // Get the current version of the old policy
                    PolicyVersion currentOldVersion = policyVersionRepository.findByPolicyIdOrderByVersionNumberDesc(policy.getPolicyId())
                            .stream()
                            .findFirst()
                            .orElseThrow(() -> new IllegalStateException("No current version found for policy"));

                    // Create a new version for the new policy
                    PolicyVersion newVersion = new PolicyVersion();
                    newVersion.setPolicy(savedNewPolicy);
                    newVersion.setVersionNumber(1);
                    // For renewal, the effective date is typically the day after the old policy expires
                    // We don't have the expiration date in the policy, but we can assume it's in the policy version?
                    // Actually, the policy version has effectiveFrom and effectiveTo. The old policy's current version effectiveTo is the expiration date.
                    // We'll set the new policy's effectiveFrom to the day after the old policy's effectiveTo.
                    // But note: the old policy's current version effectiveTo is null (because it's current).
                    // We need to store the expiration date somewhere. Let's assume we have a field in the policy for expiration date?
                    // We don't. We'll skip the date calculation for now and set a placeholder.
                    // In a real scenario, we would have the policy term and calculate accordingly.
                    newVersion.setEffectiveFrom(LocalDate.now()); // Placeholder
                    newVersion.setEffectiveTo(null);
                    newVersion.setStatus(Policy.PolicyStatus.BOUND);
                    // For renewal, we might keep the same premium or adjust. We'll keep the same for now.
                    newVersion.setPremiumAmount(currentOldVersion.getPremiumAmount());
                    policyVersionRepository.save(newVersion);

                    // Publish event for the new version
                    PolicyVersionCreatedEvent versionEvent = PolicyVersionCreatedEvent.from(newVersion, UUID.randomUUID());
                    policyEventPublisher.publishPolicyVersionCreated(versionEvent);

                    // Return the new policy as DTO
                    return policyMapper.toDto(savedNewPolicy);
                });
    }
}