
package com.healthdekho.payment.controller;

import com.healthdekho.payment.dto.PremiumPaymentHistoryResponse;
import com.healthdekho.payment.service.PremiumPaymentHistoryService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customer/payments")
public class PremiumPaymentHistoryController {

    private final PremiumPaymentHistoryService historyService;

    public PremiumPaymentHistoryController(
            PremiumPaymentHistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping("/policies/{policyNumber}/history")
    public ResponseEntity<List<PremiumPaymentHistoryResponse>>
            getPaymentHistory(
                    @AuthenticationPrincipal Jwt jwt,
                    @PathVariable String policyNumber) {

        List<PremiumPaymentHistoryResponse> response =
                historyService.getPaymentHistory(
                        jwt.getSubject(),
                        policyNumber
                );

        return ResponseEntity.ok(response);
    }
}
