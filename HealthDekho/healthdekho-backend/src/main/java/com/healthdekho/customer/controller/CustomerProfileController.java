
package com.healthdekho.customer.controller;

import com.healthdekho.customer.dto.CustomerProfileResponse;
import com.healthdekho.customer.service.CustomerProfileService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customer")
public class CustomerProfileController {

    private final CustomerProfileService customerProfileService;

    public CustomerProfileController(
            CustomerProfileService customerProfileService) {
        this.customerProfileService = customerProfileService;
    }

    @GetMapping("/profile")
    public ResponseEntity<CustomerProfileResponse> getProfile(
            Authentication authentication) {

        CustomerProfileResponse response =
                customerProfileService.getCustomerProfile(authentication);

        return ResponseEntity.ok(response);
    }
}
