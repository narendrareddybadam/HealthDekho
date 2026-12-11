
package com.healthdekho.payment.controller;

import com.healthdekho.payment.dto.PremiumInstallmentResponse;
import com.healthdekho.payment.service.PremiumPaymentScheduleService;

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
public class PremiumPaymentScheduleController {

    private final PremiumPaymentScheduleService scheduleService;

    public PremiumPaymentScheduleController(
            PremiumPaymentScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @GetMapping("/policies/{policyNumber}/installments")
    public ResponseEntity<List<PremiumInstallmentResponse>>
            getPaymentSchedule(
                    @AuthenticationPrincipal Jwt jwt,
                    @PathVariable String policyNumber) {

        List<PremiumInstallmentResponse> response =
                scheduleService.getPaymentSchedule(
                        jwt.getSubject(),
                        policyNumber
                );

        return ResponseEntity.ok(response);
    }
}
