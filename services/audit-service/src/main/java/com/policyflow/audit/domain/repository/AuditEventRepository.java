package com.policyflow.audit.domain.repository;

import com.policyflow.audit.domain.model.AuditEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AuditEventRepository extends JpaRepository<AuditEvent, UUID> {
    List<AuditEvent> findByAggregateIdAndAggregateType(UUID aggregateId, String aggregateType);
    List<AuditEvent> findByEventType(String eventType);
    List<AuditEvent> findByCorrelationId(UUID correlationId);
    List<AuditEvent> findByTimestampBetween(Instant start, Instant end);
}