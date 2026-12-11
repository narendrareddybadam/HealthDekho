
package com.healthdekho.recommendation.dto;

import java.util.List;

public record AiRecommendationResult(
        List<RecommendedProduct> recommendations
) {

    public record RecommendedProduct(
            String productCode,
            String recommendationReason,
            String suitability
    ) {
    }
}
