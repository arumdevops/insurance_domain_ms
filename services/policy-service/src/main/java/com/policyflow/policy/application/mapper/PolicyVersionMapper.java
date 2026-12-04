package com.policyflow.policy.application.mapper;

import com.policyflow.policy.application.dto.PolicyVersionDto;
import com.policyflow.policy.domain.model.PolicyVersion;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface PolicyVersionMapper {

    @Mapping(target = "policyId", source = "policy.policyId")
    PolicyVersionDto toDto(PolicyVersion policyVersion);

    @Mapping(target = "policy", ignore)
    PolicyVersion toEntity(PolicyVersionDto dto);
}