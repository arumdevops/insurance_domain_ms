package com.policyflow.rating.application.mapper;

import com.policyflow.rating.application.dto.RuleExecutionDto;
import com.policyflow.rating.domain.model.RuleExecution;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface RuleExecutionMapper {

    @Mapping(source = "rule.ruleId", target = "ruleId")
    @Mapping(source = "ruleVersion.versionId", target = "ruleVersionId")
    RuleExecutionDto toDto(RuleExecution ruleExecution);

    @Mapping(target = "rule", ignore = true)
    @Mapping(target = "ruleVersion", ignore = true)
    RuleExecution toEntity(RuleExecutionDto dto);
}
