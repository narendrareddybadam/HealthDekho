
package com.healthdekho.search.controller;

import com.healthdekho.search.dto.PolicySearchPageResponse;
import com.healthdekho.search.service.CustomerPolicySearchService;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/customer/policies")
@Validated
public class CustomerPolicySearchController {

    private final CustomerPolicySearchService searchService;

    public CustomerPolicySearchController(
            CustomerPolicySearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/search")
    public ResponseEntity<PolicySearchPageResponse> searchPolicies(

            @RequestParam(required = false)
            String policyIdentifier,

            @RequestParam(required = false)
            String customerName,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate dateOfBirth,

            @RequestParam(defaultValue = "0")
            @Min(0)
            int page,

            @RequestParam(defaultValue = "10")
            @Min(1)
            @Max(50)
            int size) {

        PolicySearchPageResponse response =
                searchService.searchPolicies(
                        policyIdentifier,
                        customerName,
                        dateOfBirth,
                        page,
                        size
                );

        return ResponseEntity.ok(response);
    }
}
