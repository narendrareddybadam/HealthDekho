
package com.healthdekho.recommendation.dto;

import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;

public record InsuranceRecommendationRequest(

        @PastOrPresent(message = "Date of birth cannot be in the future")
        LocalDate dateOfBirth,

        String insuranceGoalsAndPreferences,

        String preferredPolicyTerm,

        String insuranceType

) {
}
