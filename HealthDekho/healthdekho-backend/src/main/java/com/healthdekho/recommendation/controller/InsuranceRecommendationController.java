
package com.healthdekho.recommendation.controller;

import com.healthdekho.recommendation.dto.InsuranceRecommendationRequest;
import com.healthdekho.recommendation.dto.InsuranceRecommendationResponse;
import com.healthdekho.recommendation.service.InsuranceRecommendationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer/recommendations")
public class InsuranceRecommendationController {

    private final InsuranceRecommendationService recommendationService;

    public InsuranceRecommendationController(
            InsuranceRecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @PostMapping
    public ResponseEntity<InsuranceRecommendationResponse>
            generateRecommendations(
                    @Valid @RequestBody InsuranceRecommendationRequest request,
                    Authentication authentication) {

        String authenticatedEmail = authentication.getName();

        InsuranceRecommendationResponse response =
                recommendationService.generateRecommendations(
                        authenticatedEmail,
                        request
                );

        return ResponseEntity.ok(response);
    }
}
