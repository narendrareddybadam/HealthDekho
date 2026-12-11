
package com.healthdekho.policy.controller;

import com.healthdekho.policy.dto.PolicyPreviewResponse;
import com.healthdekho.policy.dto.PolicyRegistrationResponse;
import com.healthdekho.policy.service.PolicyPreviewService;
import com.healthdekho.policy.service.PolicyRegistrationService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customer/policies/register")
public class PolicyRegistrationController {

    private final PolicyRegistrationService policyRegistrationService;
    private final PolicyPreviewService policyPreviewService;

    public PolicyRegistrationController(
            PolicyRegistrationService policyRegistrationService,
            PolicyPreviewService policyPreviewService) {

        this.policyRegistrationService = policyRegistrationService;
        this.policyPreviewService = policyPreviewService;
    }

    /**
     * Generates a policy preview before registration.
     * This endpoint does not save the policy or installments.
     */
    @GetMapping("/preview/{productCode}")
    public ResponseEntity<PolicyPreviewResponse> previewPolicy(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String productCode) {

        PolicyPreviewResponse response =
                policyPreviewService.generatePreview(
                        jwt.getSubject(),
                        productCode
                );

        return ResponseEntity.ok(response);
    }

    /**
     * Registers the policy after customer confirmation.
     * This endpoint persists the policy and its installments.
     */
    @PostMapping("/{productCode}")
    public ResponseEntity<PolicyRegistrationResponse> registerPolicy(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String productCode) {

        PolicyRegistrationResponse response =
                policyRegistrationService.registerPolicy(
                        jwt.getSubject(),
                        productCode
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
