package com.policyflow.rating.application.mapper;

import com.policyflow.rating.application.dto.RuleVersionDto;
import com.policyflow.rating.domain.model.RuleVersion;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface RuleVersionMapper {

    RuleVersionDto toDto(RuleVersion ruleVersion);

    RuleVersion toEntity(RuleVersionDto dto);
}