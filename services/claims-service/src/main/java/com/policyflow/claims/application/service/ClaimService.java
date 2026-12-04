package com.policyflow.claims.application.service;

import com.policyflow.claims.infrastructure.web.CorrelationIdFilter;
import com.policyflow.claims.application.dto.ClaimCreateDto;
import com.policyflow.claims.application.dto.ClaimDto;
import com.policyflow.claims.domain.model.Claim;
import com.policyflow.claims.domain.repository.ClaimRepository;
import com.policyflow.claims.application.mapper.ClaimMapper;
import com.policyflow.claims.domain.event.ClaimCreatedEvent;
import com.policyflow.claims.infrastructure.kafka.ClaimEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClaimService {

    private final ClaimRepository claimRepository;
    private final ClaimMapper claimMapper;
    private final ClaimEventPublisher claimEventPublisher;

    public ClaimDto createClaim(ClaimCreateDto claimCreateDto) {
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
}