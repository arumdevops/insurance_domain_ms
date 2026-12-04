package com.policyflow.rating.application.mapper;

import com.policyflow.rating.application.dto.RuleVersionDto;
import com.policyflow.rating.domain.model.RuleVersion;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface RuleVersionMapper {

    @Mapping(source = "rule.ruleId", target = "ruleId")
    RuleVersionDto toDto(RuleVersion ruleVersion);

    @Mapping(target = "rule", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    RuleVersion toEntity(RuleVersionDto dto);
}