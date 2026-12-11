
package com.healthdekho.policy.controller;

import com.healthdekho.policy.dto.PolicySearchResponse;
import com.healthdekho.policy.service.PolicySearchService;

import jakarta.validation.constraints.NotBlank;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customer/policies")
@Validated
public class PolicySearchController {

    private final PolicySearchService policySearchService;

    public PolicySearchController(
            PolicySearchService policySearchService) {
        this.policySearchService = policySearchService;
    }

    @GetMapping("/{policyIdentifier}/payment-overview")
    public ResponseEntity<PolicySearchResponse> searchPolicy(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable @NotBlank String policyIdentifier) {

        PolicySearchResponse response =
                policySearchService.searchPolicy(
                        jwt.getSubject(),
                        policyIdentifier
                );

        return ResponseEntity.ok(response);
    }
}
