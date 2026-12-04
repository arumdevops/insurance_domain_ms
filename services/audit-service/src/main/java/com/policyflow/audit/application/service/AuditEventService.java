package com.policyflow.audit.application.service;

import com.policyflow.audit.application.dto.AuditEventDto;
import com.policyflow.audit.application.dto.ProcessedEventDto;
import com.policyflow.audit.domain.model.AuditEvent;
import com.policyflow.audit.domain.model.ProcessedEvent;
import com.policyflow.audit.domain.repository.AuditEventRepository;
import com.policyflow.audit.domain.repository.ProcessedEventRepository;
import com.policyflow.audit.application.mapper.AuditEventMapper;
import com.policyflow.audit.application.mapper.ProcessedEventMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuditEventService {

    private final AuditEventRepository auditEventRepository;
    private final ProcessedEventRepository processedEventRepository;
    private final AuditEventMapper auditEventMapper;
    private final ProcessedEventMapper processedEventMapper;

    public AuditEventDto createAuditEvent(AuditEventDto auditEventDto) {
        AuditEvent auditEvent = auditEventMapper.toEntity(auditEventDto);
        AuditEvent saved = auditEventRepository.save(auditEvent);
        return auditEventMapper.toDto(saved);
    }

    public Optional<AuditEventDto> getAuditEventById(UUID eventId) {
        return auditEventRepository.findById(eventId)
                .map(auditEventMapper::toDto);
    }

    public List<AuditEventDto> getAuditEventsByAggregate(UUID aggregateId, String aggregateType) {
        return auditEventRepository.findByAggregateIdAndAggregateType(aggregateId, aggregateType)
                .stream()
                .map(auditEventMapper::toDto)
                .collect(Collectors.toList());
    }

    public List<AuditEventDto> getAuditEventsByEventType(String eventType) {
        return auditEventRepository.findByEventType(eventType)
                .stream()
                .map(auditEventMapper::toDto)
                .collect(Collectors.toList());
    }

    public List<AuditEventDto> getAuditEventsByCorrelationId(UUID correlationId) {
        return auditEventRepository.findByCorrelationId(correlationId)
                .stream()
                .map(auditEventMapper::toDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public ProcessedEventDto markEventAsProcessed(UUID eventId, String processorService) {
        // Check if already processed
        if (processedEventRepository.findByEventId(eventId).isPresent()) {
            // Already processed, return existing
            return processedEventMapper.toDto(processedEventRepository.findByEventId(eventId).get());
        }
        ProcessedEvent processedEvent = new ProcessedEvent();
        processedEvent.setEventId(eventId);
        processedEvent.setProcessorService(processorService);
        // processedAt will be set by @PrePersist
        ProcessedEvent saved = processedEventRepository.save(processedEvent);
        return processedEventMapper.toDto(saved);
    }

    public boolean isEventProcessed(UUID eventId) {
        return processedEventRepository.findByEventId(eventId).isPresent();
    }
}