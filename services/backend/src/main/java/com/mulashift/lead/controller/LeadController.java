package com.mulashift.lead.controller;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mulashift.lead.dto.CreateLeadRequest;
import com.mulashift.lead.dto.LeadResponse;
import com.mulashift.lead.service.LeadService;

@RestController
@RequestMapping("/api/v1/leads")
public class LeadController {

    private final LeadService leadService;

    public LeadController(LeadService leadService) {
        this.leadService = leadService;
    }

    @PostMapping
    public ResponseEntity<LeadResponse> create(
            @AuthenticationPrincipal Jwt jwt,
            @RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey,
            @Valid @RequestBody CreateLeadRequest request) {
        LeadResponse response = leadService.create(
                Long.valueOf(jwt.getClaimAsString("userId")), idempotencyKey, request);
        return ResponseEntity.created(URI.create("/api/v1/leads/" + response.id())).body(response);
    }

    @GetMapping
    public List<LeadResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return leadService.listByCustomer(Long.valueOf(jwt.getClaimAsString("userId")));
    }

    @GetMapping("/{leadId}")
    public LeadResponse get(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long leadId) {
        return leadService.getByCustomer(Long.valueOf(jwt.getClaimAsString("userId")), leadId);
    }
}
