
package com.healthdekho.recommendation.service;

import com.healthdekho.persistence.entity.InsuranceProduct;
import com.healthdekho.recommendation.dto.AiRecommendationResult;
import com.healthdekho.recommendation.dto.InsuranceRecommendationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class InsuranceRecommendationAiService {

    private static final Logger logger =
            LoggerFactory.getLogger(InsuranceRecommendationAiService.class);

    private final ChatClient chatClient;
    private final InsuranceRecommendationPromptBuilder promptBuilder;

    public InsuranceRecommendationAiService(
            ChatClient.Builder chatClientBuilder,
            InsuranceRecommendationPromptBuilder promptBuilder) {

        this.chatClient = chatClientBuilder.build();
        this.promptBuilder = promptBuilder;
    }

    public AiRecommendationResult generateRecommendations(
            InsuranceRecommendationRequest request,
            int calculatedAge,
            List<InsuranceProduct> eligibleProducts) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Recommendation request cannot be null"
            );
        }

        if (eligibleProducts == null) {
            throw new IllegalArgumentException(
                    "Eligible products cannot be null"
            );
        }

        // No eligible products means no need to call Claude.
        if (eligibleProducts.isEmpty()) {
            logger.warn("No eligible insurance products found for AI recommendation.");
            return new AiRecommendationResult(List.of());
        }

        String systemPrompt = promptBuilder.buildSystemPrompt();

        String userPrompt = promptBuilder.buildUserPrompt(
                request,
                calculatedAge,
                eligibleProducts
        );

        // Diagnostic 1: Products sent to Claude.
        logger.info(
                "ELIGIBLE PRODUCTS SENT TO AI: {}",
                eligibleProducts.stream()
                        .map(InsuranceProduct::getProductCode)
                        .toList()
        );

        // Call Claude through Spring AI.
        AiRecommendationResult aiResult = chatClient.prompt()
                .system(systemPrompt)
                .user(userPrompt)
                .call()
                .entity(AiRecommendationResult.class);

        // Diagnostic 2: Raw response from Claude.
        logger.info("RAW AI RESPONSE: {}", aiResult);

        // Validate the AI response against eligible database products.
        AiRecommendationResult validatedResult =
                validateAiRecommendations(
                        aiResult,
                        eligibleProducts
                );

        // Diagnostic 3: Response after Java validation.
        logger.info("VALIDATED AI RESPONSE: {}", validatedResult);

        return validatedResult;
    }

    // Package-private visibility allows unit testing without calling Claude.
    AiRecommendationResult validateAiRecommendations(
            AiRecommendationResult aiResult,
            List<InsuranceProduct> eligibleProducts) {

        if (eligibleProducts == null) {
            throw new IllegalArgumentException(
                    "Eligible products cannot be null"
            );
        }

        if (aiResult == null || aiResult.recommendations() == null) {
            logger.warn("AI returned a null response or null recommendation list.");
            return new AiRecommendationResult(List.of());
        }

        Set<String> eligibleProductCodes = new HashSet<>();

        for (InsuranceProduct product : eligibleProducts) {

            if (product != null && product.getProductCode() != null) {
                eligibleProductCodes.add(
                        product.getProductCode().trim()
                );
            }
        }

        Set<String> alreadyRecommended = new HashSet<>();

        List<AiRecommendationResult.RecommendedProduct> validRecommendations =
                aiResult.recommendations()
                        .stream()

                        // Remove null recommendation entries.
                        .filter(recommendation -> recommendation != null)

                        // Accept only products in the eligible database list.
                        .filter(recommendation ->
                                recommendation.productCode() != null
                                        && eligibleProductCodes.contains(
                                                recommendation.productCode().trim()
                                        )
                        )

                        // Recommendation reason must be present.
                        .filter(recommendation ->
                                recommendation.recommendationReason() != null
                                        && !recommendation.recommendationReason().isBlank()
                        )

                        // Accept only supported suitability categories.
                        .filter(recommendation ->
                                recommendation.suitability() != null
                                        && (
                                            recommendation.suitability().equalsIgnoreCase("HIGH")
                                            || recommendation.suitability().equalsIgnoreCase("MEDIUM")
                                        )
                        )

                        // Remove duplicate product recommendations.
                        .filter(recommendation ->
                                alreadyRecommended.add(
                                        recommendation.productCode().trim()
                                )
                        )

                        // Normalize returned values.
                        .map(recommendation ->
                                new AiRecommendationResult.RecommendedProduct(
                                        recommendation.productCode().trim(),
                                        recommendation.recommendationReason().trim(),
                                        recommendation.suitability().trim().toUpperCase()
                                )
                        )

                        .toList();

        return new AiRecommendationResult(validRecommendations);
    }
}
