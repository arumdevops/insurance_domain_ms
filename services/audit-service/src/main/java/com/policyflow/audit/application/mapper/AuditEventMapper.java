package com.policyflow.audit.application.mapper;

import com.policyflow.audit.application.dto.AuditEventDto;
import com.policyflow.audit.domain.model.AuditEvent;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface AuditEventMapper {

    AuditEventDto toDto(AuditEvent auditEvent);

    AuditEvent toEntity(AuditEventDto dto);
}