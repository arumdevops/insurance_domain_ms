package com.policyflow.policy.infrastructure.web.controller;

import com.policyflow.policy.application.dto.EndorsementDto;
import com.policyflow.policy.application.dto.EndorsementRequest;
import com.policyflow.policy.application.dto.PolicyDto;
import com.policyflow.policy.application.dto.PolicyVersionDto;
import com.policyflow.policy.application.service.PolicyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/policies")
@RequiredArgsConstructor
public class PolicyController {
    private final PolicyService service;

    @GetMapping("/{id}")
    public PolicyDto get(@PathVariable("id") UUID id) {
        return service.get(id);
    }

    @PostMapping("/{id}/activate")
    public PolicyDto activate(@PathVariable("id") UUID id) {
        return service.activate(id);
    }

    @PostMapping("/{id}/cancel")
    public PolicyDto cancel(@PathVariable("id") UUID id) {
        return service.cancel(id);
    }

    @PostMapping("/{id}/renew")
    public PolicyDto renew(@PathVariable("id") UUID id) {
        return service.renew(id);
    }

    @GetMapping("/{id}/versions")
    public List<PolicyVersionDto> history(@PathVariable("id") UUID id) {
        return service.history(id);
    }

    @GetMapping("/{id}/versions/as-of")
    public PolicyVersionDto asOf(@PathVariable("id") UUID id,
                                 @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.asOf(id, date);
    }

    @PostMapping("/{id}/endorsements")
    @ResponseStatus(HttpStatus.CREATED)
    public EndorsementDto endorse(@PathVariable("id") UUID id, @Valid @RequestBody EndorsementRequest request) {
        return service.endorse(id, request);
    }
}
