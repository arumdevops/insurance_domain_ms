package com.policyflow.claims.application.service;

import com.policyflow.claims.infrastructure.web.CorrelationIdFilter;
import com.policyflow.claims.application.dto.ClaimCreateDto;
import com.policyflow.claims.application.dto.ClaimDto;
import com.policyflow.claims.domain.model.Claim;
import com.policyflow.claims.domain.repository.ClaimRepository;
import com.policyflow.claims.application.mapper.ClaimMapper;
import com.policyflow.claims.domain.event.ClaimCreatedEvent;
import com.policyflow.claims.infrastructure.kafka.ClaimEventPublisher;
import com.policyflow.claims.infrastructure.client.PolicyClient;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final ClaimMapper claimMapper;
    private final ClaimEventPublisher claimEventPublisher;
    private final PolicyClient policyClient;

    /** Policies in these states do not cover new claims. */
    private static final Set<String> NOT_CLAIMABLE = Set.of("CANCELLED", "EXPIRED", "SUSPENDED");

    public ClaimDto createClaim(ClaimCreateDto claimCreateDto) {
        validatePolicy(claimCreateDto);
        Claim claim = claimMapper.toEntity(claimCreateDto);
        claim.setStatus(Claim.ClaimStatus.SUBMITTED);
        Claim savedClaim = claimRepository.save(claim);
        // Publish event
        ClaimCreatedEvent event = ClaimCreatedEvent.from(savedClaim, CorrelationIdFilter.current());
        claimEventPublisher.publishClaimCreated(event);
        return claimMapper.toDto(savedClaim);
    }

    public ClaimDto getClaimById(UUID claimId) {
        return claimRepository.findById(claimId)
                .map(claimMapper::toDto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Claim not found"));
    }

    private void validatePolicy(ClaimCreateDto dto) {
        PolicyClient.PolicySummary policy = policyClient.find(dto.getPolicyId())
                .orElseThrow(() -> unprocessable("Policy " + dto.getPolicyId() + " not found"));
        if (!policy.customerId().equals(dto.getCustomerId())) {
            throw unprocessable("Policy " + dto.getPolicyId() + " does not belong to customer " + dto.getCustomerId());
        }
        if (NOT_CLAIMABLE.contains(policy.status())) {
            throw unprocessable("Policy " + dto.getPolicyId() + " is " + policy.status() + " and cannot take new claims");
        }
    }

    private static ResponseStatusException unprocessable(String message) {
        return new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, message);
    }
}
