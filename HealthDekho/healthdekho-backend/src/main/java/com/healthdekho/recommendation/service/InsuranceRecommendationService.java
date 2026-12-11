
package com.healthdekho.recommendation.service;

import com.healthdekho.persistence.entity.Customer;
import com.healthdekho.persistence.entity.InsuranceProduct;
import com.healthdekho.persistence.repository.customer.CustomerRepository;
import com.healthdekho.recommendation.dto.AiRecommendationResult;
import com.healthdekho.recommendation.dto.InsuranceRecommendationRequest;
import com.healthdekho.recommendation.dto.InsuranceRecommendationResponse;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class InsuranceRecommendationService {

    private final CustomerRepository customerRepository;
    private final CustomerDateOfBirthValidator dateOfBirthValidator;
    private final CustomerAgeCalculator ageCalculator;
    private final EligibleProductService eligibleProductService;
    private final InsuranceRecommendationAiService aiService;
    private final AiRecommendationPersistenceService persistenceService;

    public InsuranceRecommendationService(
            CustomerRepository customerRepository,
            CustomerDateOfBirthValidator dateOfBirthValidator,
            CustomerAgeCalculator ageCalculator,
            EligibleProductService eligibleProductService,
            InsuranceRecommendationAiService aiService,
            AiRecommendationPersistenceService persistenceService) {

        this.customerRepository = customerRepository;
        this.dateOfBirthValidator = dateOfBirthValidator;
        this.ageCalculator = ageCalculator;
        this.eligibleProductService = eligibleProductService;
        this.aiService = aiService;
        this.persistenceService = persistenceService;
    }

    public InsuranceRecommendationResponse generateRecommendations(
            String authenticatedEmail,
            InsuranceRecommendationRequest request) {

        if (authenticatedEmail == null || authenticatedEmail.isBlank()) {
            throw new IllegalArgumentException(
                    "Authenticated customer email is required"
            );
        }

        if (request == null) {
            throw new IllegalArgumentException(
                    "Recommendation request cannot be null"
            );
        }

        validateAtLeastOnePreference(request);

        Customer customer = customerRepository
                .findByEmailIgnoreCase(authenticatedEmail)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Authenticated customer was not found"
                ));

        LocalDate dateOfBirth =
                dateOfBirthValidator.resolveDateOfBirth(customer, request);

        int calculatedAge = ageCalculator.calculateAge(dateOfBirth);

        List<InsuranceProduct> eligibleProducts =
                eligibleProductService.findEligibleProducts(
                        customer.getCustomerId(),
                        calculatedAge
                );

        AiRecommendationResult aiResult =
                aiService.generateRecommendations(
                        request,
                        calculatedAge,
                        eligibleProducts
                );

        var savedRecommendations = persistenceService.saveRecommendations(
                customer,
                request,
                calculatedAge,
                aiResult,
                eligibleProducts
        );

        return buildResponse(
                savedRecommendations.stream()
                        .map(com.healthdekho.persistence.entity.PolicyRecommendation::getRecommendationId)
                        .filter(java.util.Objects::nonNull)
                        .toList(),
                calculatedAge,
                aiResult,
                eligibleProducts
        );
    }

    private void validateAtLeastOnePreference(
            InsuranceRecommendationRequest request) {

        boolean hasDateOfBirth = request.dateOfBirth() != null;

        boolean hasGoals =
                request.insuranceGoalsAndPreferences() != null
                && !request.insuranceGoalsAndPreferences().isBlank();

        boolean hasPreferredTerm =
                request.preferredPolicyTerm() != null
                && !request.preferredPolicyTerm().isBlank();

        boolean hasInsuranceType =
                request.insuranceType() != null
                && !request.insuranceType().isBlank();

        if (!hasDateOfBirth
                && !hasGoals
                && !hasPreferredTerm
                && !hasInsuranceType) {

            throw new IllegalArgumentException(
                    "Provide at least one recommendation preference"
            );
        }
    }

    private InsuranceRecommendationResponse buildResponse(
            List<Long> recommendationIds,
            int calculatedAge,
            AiRecommendationResult aiResult,
            List<InsuranceProduct> eligibleProducts) {

        Map<String, InsuranceProduct> productMap = new HashMap<>();

        for (InsuranceProduct product : eligibleProducts) {
            productMap.put(product.getProductCode(), product);
        }

        List<InsuranceRecommendationResponse.RecommendedInsuranceProduct>
                recommendations = aiResult.recommendations()
                .stream()
                .map(recommendation -> {
                    InsuranceProduct product =
                            productMap.get(recommendation.productCode());

                    if (product == null) {
                        throw new IllegalStateException(
                                "Recommended product was not found in eligible products"
                        );
                    }

                    return new InsuranceRecommendationResponse
                            .RecommendedInsuranceProduct(
                                    product.getProductCode(),
                                    product.getPolicyName(),
                                    product.getPolicyType(),
                                    product.getTermMonths(),
                                    product.getSumInsured(),
                                    product.getPremiumFrequency(),
                                    product.getPremiumAmount(),
                                    recommendation.recommendationReason(),
                                    recommendation.suitability()
                            );
                })
                .toList();

        return new InsuranceRecommendationResponse(
                recommendationIds,
                calculatedAge,
                recommendations
        );
    }
}
