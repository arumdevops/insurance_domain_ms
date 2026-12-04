package com.policyflow.rating.application.mapper;

import com.policyflow.rating.application.dto.RuleExecutionDto;
import com.policyflow.rating.domain.model.RuleExecution;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface RuleExecutionMapper {

    RuleExecutionDto toDto(RuleExecution ruleExecution);

    RuleExecution toEntity(RuleExecutionDto dto);
}