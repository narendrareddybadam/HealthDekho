
package com.healthdekho.payment.controller;

import com.healthdekho.payment.dto.PremiumPaymentRequest;
import com.healthdekho.payment.dto.PremiumPaymentResponse;
import com.healthdekho.payment.service.PremiumPaymentProcessingService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customer/payments")
public class PremiumPaymentProcessingController {

    private final PremiumPaymentProcessingService paymentService;

    public PremiumPaymentProcessingController(
            PremiumPaymentProcessingService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/policies/{policyNumber}/process")
    public ResponseEntity<List<PremiumPaymentResponse>> processPayment(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable String policyNumber,
            @Valid @RequestBody PremiumPaymentRequest request) {

        List<PremiumPaymentResponse> response =
                paymentService.processPayment(
                        jwt.getSubject(),
                        policyNumber,
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
