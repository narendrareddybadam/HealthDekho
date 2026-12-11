package com.healthdekho.recommendation.dto;

import java.math.BigDecimal;
import java.util.List;

public record InsuranceRecommendationResponse(
        List<Long> recommendationIds,
        Integer calculatedAge,
        List<RecommendedInsuranceProduct> recommendations) {
    public record RecommendedInsuranceProduct(
            String productCode,
            String policyName,
            String policyType,
            Integer termMonths,
            BigDecimal sumInsured,
            String premiumFrequency,
            BigDecimal premiumAmount,
            String recommendationReason,
            String suitability) { }
}
