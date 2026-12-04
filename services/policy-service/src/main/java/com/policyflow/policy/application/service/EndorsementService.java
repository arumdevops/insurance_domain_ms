package com.policyflow.policy.application.service;

import com.policyflow.policy.application.dto.EndorsementDto;
import com.policyflow.policy.application.dto.PolicyVersionDto;
import com.policyflow.policy.domain.model.Endorsement;
import com.policyflow.policy.domain.model.PolicyVersion;
import com.policyflow.policy.domain.repository.EndorsementRepository;
import com.policyflow.policy.domain.repository.PolicyRepository;
import com.policyflow.policy.domain.repository.PolicyVersionRepository;
import com.policyflow.policy.application.service.PolicyVersionService;
import lombok.RequiredArgsConstructor;
import org.mapstruct.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EndorsementService {

    private final EndorsementRepository endorsementRepository;
    private final PolicyRepository policyRepository;
    private final PolicyVersionRepository policyVersionRepository;
    private final PolicyVersionService policyVersionService;
    private final EndorsementMapper endorsementMapper;

    public EndorsementDto createEndorsement(UUID policyId, EndorsementDto endorsementDto) {
        // Validate the policy exists
        policyRepository.findById(policyId)
                .orElseThrow(() -> new IllegalStateException("Policy not found"));

        // Create the endorsement
        Endorsement endorsement = endorsementMapper.toEntity(endorsementDto);
        // We don't have policyId in the entity, but we have a policy reference
        // We'll set the policy reference by fetching the policy.
        endorsement.setPolicy(policyRepository.findById(policyId).orElseThrow());

        // Save the endorsement
        Endorsement savedEndorsement = endorsementRepository.save(endorsement);

        // Create a new policy version for the endorsement using the PolicyVersionService
        // We need to create a PolicyVersionDto from the endorsement data and the current policy state.
        // For simplicity, we'll create a new version with:
        //   - versionNumber: current version + 1
        //   - effectiveFrom: endorsement effective date
        //   - effectiveTo: null (until next change)
        //   - status: same as current policy status
        //   - premiumAmount: current premium + endorsement premium change

        // Get the current policy version
        PolicyVersion currentVersion = policyVersionRepository.findByPolicyIdOrderByVersionNumberDesc(policyId)
                .stream()
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No current version found for policy"));

        // Create a new policy version DTO
        PolicyVersionDto newVersionDto = new PolicyVersionDto();
        newVersionDto.setVersionNumber(currentVersion.getVersionNumber() + 1);
        newVersionDto.setEffectiveFrom(endorsementDto.getEffectiveDate());
        newVersionDto.setEffectiveTo(null);
        newVersionDto.setStatus(currentVersion.getStatus());
        newVersionDto.setPremiumAmount(currentVersion.getPremiumAmount().add(endorsementDto.getPremiumChange()));
        // Note: policyId is not set in the DTO because the PolicyVersionService will set the policy reference using the policyId passed to createNewVersion

        // Use the PolicyVersionService to create the new version (which will publish the event)
        PolicyVersionDto createdVersionDto = policyVersionService.createNewVersion(policyId, newVersionDto);

        // Update the endorsement to point to the new version
        savedEndorsement.setVersionId(createdVersionDto.getVersionId());
        endorsementRepository.save(savedEndorsement);

        // Return the endorsement DTO
        return endorsementMapper.toDto(savedEndorsement);
    }

    public Optional<EndorsementDto> getEndorsementById(UUID endorsementId) {
        return endorsementRepository.findById(endorsementId)
                .map(endorsementMapper::toDto);
    }
}