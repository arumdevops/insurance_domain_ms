package com.policyflow.policy.application.service;

import com.policyflow.policy.infrastructure.web.CorrelationIdFilter;
import com.policyflow.policy.application.dto.EndorsementDto;
import com.policyflow.policy.application.dto.EndorsementRequest;
import com.policyflow.policy.application.dto.PolicyDto;
import com.policyflow.policy.application.dto.PolicyVersionDto;
import com.policyflow.policy.domain.event.PolicyActivatedEvent;
import com.policyflow.policy.domain.event.PolicyVersionCreatedEvent;
import com.policyflow.policy.domain.model.Endorsement;
import com.policyflow.policy.domain.model.Policy;
import com.policyflow.policy.domain.model.Policy.PolicyStatus;
import com.policyflow.policy.domain.model.PolicyVersion;
import com.policyflow.policy.domain.repository.EndorsementRepository;
import com.policyflow.policy.domain.repository.PolicyRepository;
import com.policyflow.policy.domain.repository.PolicyVersionRepository;
import com.policyflow.policy.infrastructure.kafka.PolicyEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PolicyService {
    private final PolicyRepository policies;
    private final PolicyVersionRepository versions;
    private final EndorsementRepository endorsements;
    private final PolicyEventPublisher events;

    public PolicyDto get(UUID id) {
        return PolicyDto.from(find(id));
    }

    public PolicyDto activate(UUID id) {
        Policy policy = find(id);
        require(policy.getStatus() == PolicyStatus.BOUND, policy);
        changeStatus(policy, PolicyStatus.ACTIVE);
        events.publishPolicyActivated(PolicyActivatedEvent.from(policy, CorrelationIdFilter.current()));
        return PolicyDto.from(policy);
    }

    public PolicyDto cancel(UUID id) {
        Policy policy = find(id);
        require(isOpen(policy), policy);
        changeStatus(policy, PolicyStatus.CANCELLED);
        return PolicyDto.from(policy);
    }

    public PolicyDto renew(UUID id) {
        Policy old = find(id);
        require(old.getStatus() == PolicyStatus.ACTIVE, old);
        BigDecimal premium = current(id).getPremiumAmount();

        Policy renewal = new Policy();
        renewal.setCustomerId(old.getCustomerId());
        renewal.setStatus(PolicyStatus.BOUND);
        Policy saved = policies.save(renewal);
        addVersion(saved, 1, LocalDate.now(), premium);
        changeStatus(old, PolicyStatus.RENEWED);
        return PolicyDto.from(saved);
    }

    public List<PolicyVersionDto> history(UUID id) {
        find(id);
        return versions.findByPolicy_PolicyIdOrderByVersionNumberDesc(id).stream()
                .map(PolicyVersionDto::from)
                .toList();
    }

    public PolicyVersionDto asOf(UUID id, LocalDate date) {
        return versions.findByPolicyIdAndDate(id, date)
                .map(PolicyVersionDto::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No version on that date"));
    }

    public EndorsementDto endorse(UUID id, EndorsementRequest request) {
        Policy policy = find(id);
        require(isOpen(policy), policy);
        PolicyVersion previous = current(id);
        if (!request.effectiveDate().isAfter(previous.getEffectiveFrom())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "effectiveDate must be after " + previous.getEffectiveFrom());
        }
        previous.setEffectiveTo(request.effectiveDate().minusDays(1));
        PolicyVersion next = addVersion(policy, previous.getVersionNumber() + 1, request.effectiveDate(),
                previous.getPremiumAmount().add(request.premiumChange()));

        Endorsement endorsement = new Endorsement();
        endorsement.setPolicy(policy);
        endorsement.setVersion(next);
        endorsement.setType(request.type());
        endorsement.setPremiumChange(request.premiumChange());
        endorsement.setEffectiveDate(request.effectiveDate());
        endorsement.setDescription(request.description());
        return EndorsementDto.from(endorsements.save(endorsement));
    }

    private PolicyVersion addVersion(Policy policy, int number, LocalDate from, BigDecimal premium) {
        PolicyVersion version = new PolicyVersion();
        version.setPolicy(policy);
        version.setVersionNumber(number);
        version.setEffectiveFrom(from);
        version.setStatus(policy.getStatus());
        version.setPremiumAmount(premium);
        PolicyVersion saved = versions.save(version);
        events.publishPolicyVersionCreated(PolicyVersionCreatedEvent.from(saved, CorrelationIdFilter.current()));
        return saved;
    }

    private void changeStatus(Policy policy, PolicyStatus status) {
        policy.setStatus(status);
        current(policy.getPolicyId()).setStatus(status);
    }

    private PolicyVersion current(UUID policyId) {
        return versions.findByPolicy_PolicyIdOrderByVersionNumberDesc(policyId).stream()
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "Policy has no version"));
    }

    private boolean isOpen(Policy policy) {
        return policy.getStatus() == PolicyStatus.BOUND || policy.getStatus() == PolicyStatus.ACTIVE;
    }

    private Policy find(UUID id) {
        return policies.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Policy not found"));
    }

    private void require(boolean allowed, Policy policy) {
        if (!allowed) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Not allowed in state " + policy.getStatus());
        }
    }
}
