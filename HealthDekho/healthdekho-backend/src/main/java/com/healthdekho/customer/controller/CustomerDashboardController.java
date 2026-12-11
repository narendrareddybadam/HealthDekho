
package com.healthdekho.customer.controller;

import java.util.List;

import com.healthdekho.customer.dto.CustomerPolicyResponse;
import com.healthdekho.customer.service.CustomerDashboardService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customer/dashboard")
public class CustomerDashboardController {

    private final CustomerDashboardService customerDashboardService;

    public CustomerDashboardController(
            CustomerDashboardService customerDashboardService) {

        this.customerDashboardService = customerDashboardService;
    }

    @GetMapping("/policies")
    public ResponseEntity<List<CustomerPolicyResponse>> getCustomerPolicies(
            @AuthenticationPrincipal Jwt jwt) {

        String email = jwt.getSubject();

        List<CustomerPolicyResponse> policies =
                customerDashboardService.getCustomerPolicies(email);

        return ResponseEntity.ok(policies);
    }
}
