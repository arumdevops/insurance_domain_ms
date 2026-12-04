package com.policyflow.claims.infrastructure.web.controller;

import com.policyflow.claims.application.dto.ClaimCreateDto;
import com.policyflow.claims.application.dto.ClaimDto;
import com.policyflow.claims.application.service.ClaimService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/claims")
@RequiredArgsConstructor
public class ClaimController {

    private final ClaimService claimService;

    @Operation(summary = "Create a new claim (FNOL)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Claim created",
                    content = @Content(schema = @Schema(implementation = ClaimDto.class))),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    @PostMapping
    public ResponseEntity<ClaimDto> createClaim(@Valid @RequestBody ClaimCreateDto claimCreateDto) {
        ClaimDto claimDto = claimService.createClaim(claimCreateDto);
        return ResponseEntity.ok(claimDto);
    }

    @Operation(summary = "Get claim by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Claim found",
                    content = @Content(schema = @Schema(implementation = ClaimDto.class))),
            @ApiResponse(responseCode = "404", description = "Claim not found")
    })
    @GetMapping("/{claimId}")
    public ResponseEntity<ClaimDto> getClaimById(@PathVariable UUID claimId) {
        ClaimDto claimDto = claimService.getClaimById(claimId);
        return ResponseEntity.ok(claimDto);
    }
}