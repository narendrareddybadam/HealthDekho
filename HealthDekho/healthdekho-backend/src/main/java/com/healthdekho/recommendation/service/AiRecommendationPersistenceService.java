package com.healthdekho.recommendation.service;

import com.healthdekho.persistence.entity.Customer;
import com.healthdekho.persistence.entity.InsuranceProduct;
import com.healthdekho.persistence.entity.PolicyRecommendation;
import com.healthdekho.persistence.repository.recommendation.PolicyRecommendationRepository;
import com.healthdekho.recommendation.dto.AiRecommendationResult;
import com.healthdekho.recommendation.dto.InsuranceRecommendationRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class AiRecommendationPersistenceService {
    private static final String MODEL_NAME = "Anthropic Claude Haiku";
    private static final String MODEL_VERSION = "4.5";
    private final PolicyRecommendationRepository recommendationRepository;
    private final String modelId;

    public AiRecommendationPersistenceService(PolicyRecommendationRepository recommendationRepository,
            @Value("${BEDROCK_CONVERSE_MODEL}") String modelId) {
        this.recommendationRepository = recommendationRepository;
        this.modelId = modelId;
    }

    @Transactional
    public List<PolicyRecommendation> saveRecommendations(Customer customer,
            InsuranceRecommendationRequest request, int calculatedAge,
            AiRecommendationResult aiResult, List<InsuranceProduct> eligibleProducts) {
        if (customer == null || request == null || aiResult == null
                || aiResult.recommendations() == null || eligibleProducts == null) {
            throw new IllegalArgumentException("Customer, request, AI result and eligible products are required");
        }
        Map<String, InsuranceProduct> eligible = new HashMap<>();
        for (InsuranceProduct product : eligibleProducts) {
            if (product == null || product.getProductCode() == null) {
                throw new IllegalArgumentException("Eligible product or product code cannot be null");
            }
            eligible.put(product.getProductCode().trim(), product);
        }
        String goal = normalize(request.insuranceGoalsAndPreferences());
        if (goal == null) goal = buildGoal(request);
        if (goal != null && goal.length() > 500) goal = goal.substring(0, 500);
        String model = (MODEL_NAME + " " + MODEL_VERSION);
        if (model.length() > 100) model = model.substring(0, 100);

        List<PolicyRecommendation> rows = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (AiRecommendationResult.RecommendedProduct item : aiResult.recommendations()) {
            if (item == null || item.productCode() == null || item.productCode().isBlank())
                throw new IllegalArgumentException("Recommended product code cannot be empty");
            String code = item.productCode().trim();
            InsuranceProduct product = eligible.get(code);
            if (product == null) throw new IllegalArgumentException("AI recommended an ineligible product: " + code);
            if (!seen.add(code)) throw new IllegalArgumentException("Duplicate recommended product: " + code);
            String reason = normalize(item.recommendationReason());
            if (reason == null) throw new IllegalArgumentException("Recommendation reason cannot be empty");
            String suitability = normalize(item.suitability());
            if (suitability == null || !(suitability.equalsIgnoreCase("HIGH") || suitability.equalsIgnoreCase("MEDIUM")))
                throw new IllegalArgumentException("Suitability must be HIGH or MEDIUM");
            rows.add(PolicyRecommendation.create(customer, product, goal, calculatedAge,
                    reason, "Suitability: " + suitability.toUpperCase(), model));
        }
        return rows.isEmpty() ? List.of() : recommendationRepository.saveAll(rows);
    }

    private String buildGoal(InsuranceRecommendationRequest request) {
        List<String> parts = new ArrayList<>();
        if (normalize(request.preferredPolicyTerm()) != null) parts.add("Preferred term: " + request.preferredPolicyTerm().trim());
        if (normalize(request.insuranceType()) != null) parts.add("Insurance type: " + request.insuranceType().trim());
        return parts.isEmpty() ? null : String.join("; ", parts);
    }

    private String normalize(String value) { return value == null || value.isBlank() ? null : value.trim(); }
}
