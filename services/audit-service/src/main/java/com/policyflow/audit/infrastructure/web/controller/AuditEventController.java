package com.policyflow.audit.infrastructure.web.controller;

import com.policyflow.audit.application.dto.AuditEventDto;
import com.policyflow.audit.application.dto.ProcessedEventDto;
import com.policyflow.audit.application.service.AuditEventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/audit")
@RequiredArgsConstructor
public class AuditEventController {

    private final AuditEventService auditEventService;

    @Operation(summary = "Create an audit event (internal use)")
    @ApiResponse(responseCode = "200", description = "Audit event created")
    @PostMapping("/events")
    public ResponseEntity<AuditEventDto> createAuditEvent(@RequestBody com.policyflow.audit.application.dto.AuditEventDto auditEventDto) {
        com.policyflow.audit.application.dto.AuditEventDto created = auditEventService.createAuditEvent(auditEventDto);
        return ResponseEntity.ok(created);
    }

    @Operation(summary = "Get audit event by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Audit event found",
                    content = @Content(schema = @Schema(implementation = com.policyflow.audit.application.dto.AuditEventDto.class))),
            @ApiResponse(responseCode = "404", description = "Audit event not found")
    })
    @GetMapping("/events/{eventId}")
    public ResponseEntity<AuditEventDto> getAuditEventById(@PathVariable UUID eventId) {
        return auditEventService.getAuditEventById(eventId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Get audit events by aggregate (entity) ID and type")
    @ApiResponse(responseCode = "200", description = "List of audit events for the aggregate")
    @GetMapping("/aggregates/{aggregateType}/{aggregateId}/events")
    public ResponseEntity<List<AuditEventDto>> getAuditEventsByAggregate(@PathVariable String aggregateType,
                                                                         @PathVariable UUID aggregateId) {
        List<AuditEventDto> events = auditEventService.getAuditEventsByAggregate(aggregateId, aggregateType);
        return ResponseEntity.ok(events);
    }

    @Operation(summary = "Get audit events by event type")
    @ApiResponse(responseCode = "200", description = "List of audit events by type")
    @GetMapping("/events/type/{eventType}")
    public ResponseEntity<List<AuditEventDto>> getAuditEventsByEventType(@PathVariable String eventType) {
        List<AuditEventDto> events = auditEventService.getAuditEventsByEventType(eventType);
        return ResponseEntity.ok(events);
    }

    @Operation(summary = "Get audit events by correlation ID")
    @ApiResponse(responseCode = "200", description = "List of audit events by correlation ID")
    @GetMapping("/events/correlation/{correlationId}")
    public ResponseEntity<List<AuditEventDto>> getAuditEventsByCorrelationId(@PathVariable UUID correlationId) {
        List<AuditEventDto> events = auditEventService.getAuditEventsByCorrelationId(correlationId);
        return ResponseEntity.ok(events);
    }

    @Operation(summary = "Mark an event as processed by a service")
    @ApiResponse(responseCode = "200", description = "Processed event recorded")
    @PostMapping("/processed")
    public ResponseEntity<ProcessedEventDto> markEventAsProcessed(@RequestBody com.policyflow.audit.application.dto.ProcessedEventDto processedEventDto) {
        com.policyflow.audit.application.dto.ProcessedEventDto recorded = auditEventService.markEventAsProcessed(
                processedEventDto.getEventId(),
                processedEventDto.getProcessorService()
        );
        return ResponseEntity.ok(recorded);
    }

    @Operation(summary = "Check if an event has been processed")
    @ApiResponse(responseCode = "200", description = "Processing status")
    @GetMapping("/processed/{eventId}")
    public ResponseEntity<Boolean> isEventProcessed(@PathVariable UUID eventId) {
        boolean processed = auditEventService.isEventProcessed(eventId);
        return ResponseEntity.ok(processed);
    }
}