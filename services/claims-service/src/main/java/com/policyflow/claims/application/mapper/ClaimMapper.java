package com.policyflow.claims.application.mapper;

import com.policyflow.claims.application.dto.ClaimDto;
import com.policyflow.claims.application.dto.ClaimCreateDto;
import com.policyflow.claims.domain.model.Claim;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ClaimMapper {

    ClaimDto toDto(Claim claim);

    Claim toEntity(ClaimDto dto);

    Claim toEntity(ClaimCreateDto dto);
}