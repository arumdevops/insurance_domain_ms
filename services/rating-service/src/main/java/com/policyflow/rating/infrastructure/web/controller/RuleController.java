package com.policyflow.rating.infrastructure.web.controller;

import com.policyflow.rating.application.dto.RuleDto;
import com.policyflow.rating.application.dto.RuleVersionDto;
import com.policyflow.rating.application.service.RuleEngineService;
import com.policyflow.rating.application.service.RuleService;
import com.policyflow.rating.application.dto.QuoteEvaluationRequest;
import com.policyflow.rating.application.dto.QuoteEvaluationResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/rules")
@RequiredArgsConstructor
public class RuleController {

    private final RuleService ruleService;
    private final RuleEngineService ruleEngineService;

    @Operation(summary = "Create a new rule")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Rule created",
                    content = @Content(schema = @Schema(implementation = RuleDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    @PostMapping
    public ResponseEntity<RuleDto> createRule(@Valid @RequestBody RuleDto ruleDto) {
        RuleDto created = ruleService.createRule(ruleDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Get rule by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Rule found",
                    content = @Content(schema = @Schema(implementation = RuleDto.class))),
            @ApiResponse(responseCode = "404", description = "Rule not found")
    })
    @GetMapping("/{ruleId}")
    public ResponseEntity<RuleDto> getRuleById(@PathVariable UUID ruleId) {
        return ruleService.getRuleById(ruleId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Get all rules")
    @ApiResponse(responseCode = "200", description = "List of rules")
    @GetMapping
    public ResponseEntity<List<RuleDto>> getAllRules() {
        List<RuleDto> rules = ruleService.getAllRules();
        return ResponseEntity.ok(rules);
    }

    @Operation(summary = "Update an existing rule")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Rule updated",
                    content = @Content(schema = @Schema(implementation = RuleDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "404", description = "Rule not found")
    })
    @PutMapping("/{ruleId}")
    public ResponseEntity<RuleDto> updateRule(@PathVariable UUID ruleId,
                                              @Valid @RequestBody RuleDto ruleDto) {
        return ruleService.updateRule(ruleId, ruleDto)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @Operation(summary = "Delete a rule")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Rule deleted"),
            @ApiResponse(responseCode = "404", description = "Rule not found")
    })
    @DeleteMapping("/{ruleId}")
    public ResponseEntity<Void> deleteRule(@PathVariable UUID ruleId) {
        ruleService.deleteRule(ruleId);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Create a new version of a rule")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Rule version created",
                    content = @Content(schema = @Schema(implementation = RuleVersionDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "404", description = "Rule not found")
    })
    @PostMapping("/{ruleId}/versions")
    public ResponseEntity<RuleVersionDto> createRuleVersion(@PathVariable UUID ruleId,
                                                            @Valid @RequestBody RuleVersionDto ruleVersionDto) {
        RuleVersionDto created = ruleService.createRuleVersion(ruleId, ruleVersionDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @Operation(summary = "Get all versions of a rule")
    @ApiResponse(responseCode = "200", description = "List of rule versions")
    @GetMapping("/{ruleId}/versions")
    public ResponseEntity<List<RuleVersionDto>> getRuleVersions(@PathVariable UUID ruleId) {
        List<RuleVersionDto> versions = ruleService.getRuleVersions(ruleId);
        return ResponseEntity.ok(versions);
    }

    @Operation(summary = "Get a specific rule version")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Rule version found",
                    content = @Content(schema = @Schema(implementation = RuleVersionDto.class))),
            @ApiResponse(responseCode = "404", description = "Rule version not found")
    })
    @GetMapping("/versions/{versionId}")
    public ResponseEntity<RuleVersionDto> getRuleVersionById(@PathVariable UUID versionId) {
        return ruleService.getRuleVersionById(versionId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Evaluation endpoint
    @Operation(summary = "Evaluate rules for a quote")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Evaluation result",
                    content = @Content(schema = @Schema(implementation = QuoteEvaluationResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    @PostMapping("/evaluate/quote")
    public ResponseEntity<QuoteEvaluationResponse> evaluateQuote(
            @Valid @RequestBody QuoteEvaluationRequest request) {
        RuleEngineService.QuoteEvaluationResult result = ruleEngineService.evaluateQuote(request.getQuoteId(), request.getAttributes());
        QuoteEvaluationResponse response = new QuoteEvaluationResponse();
        response.setDecision(result.getDecision());
        response.setPremiumAdjustmentFactor(result.getPremiumAdjustmentFactor());
        return ResponseEntity.ok(response);
    }
}