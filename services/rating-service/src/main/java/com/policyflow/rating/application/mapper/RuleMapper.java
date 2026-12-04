package com.policyflow.rating.application.mapper;

import com.policyflow.rating.application.dto.RuleDto;
import com.policyflow.rating.domain.model.Rule;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface RuleMapper {

    RuleDto toDto(Rule rule);

    Rule toEntity(RuleDto dto);
}