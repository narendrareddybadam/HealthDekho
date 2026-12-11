
package com.healthdekho.recommendation.service;

import com.healthdekho.persistence.entity.InsuranceProduct;
import com.healthdekho.recommendation.dto.InsuranceRecommendationRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InsuranceRecommendationPromptBuilderTest {

    private InsuranceRecommendationPromptBuilder promptBuilder;

    @BeforeEach
    void setUp() {
        promptBuilder = new InsuranceRecommendationPromptBuilder();
    }

    @Test
    void shouldBuildSystemPromptWithStrictRules() {

        String prompt = promptBuilder.buildSystemPrompt();

        assertNotNull(prompt);
        assertTrue(prompt.contains("ONLY from the supplied eligible product list"));
        assertTrue(prompt.contains("Never invent or modify product codes"));
        assertTrue(prompt.contains("empty recommendations list"));
        assertTrue(prompt.contains("valid JSON"));
    }

    @Test
    void shouldIncludeCustomerPreferencesAndEligibleProducts() {

        InsuranceRecommendationRequest request =
                new InsuranceRecommendationRequest(
                        null,
                        "Family financial protection",
                        "20 years",
                        "LIFE"
                );

        InsuranceProduct product = mock(InsuranceProduct.class);

        when(product.getProductCode()).thenReturn("HD-TERM-001");
        when(product.getPolicyName()).thenReturn("Secure Term Plan");
        when(product.getPolicyType()).thenReturn("LIFE");
        when(product.getTermMonths()).thenReturn(240);
        when(product.getSumInsured()).thenReturn(new BigDecimal("5000000"));
        when(product.getPremiumFrequency()).thenReturn("MONTHLY");
        when(product.getPremiumAmount()).thenReturn(new BigDecimal("1250"));
        when(product.getMinEntryAge()).thenReturn(18);
        when(product.getMaxEntryAge()).thenReturn(60);

        String prompt = promptBuilder.buildUserPrompt(
                request,
                26,
                List.of(product)
        );

        assertTrue(prompt.contains("Calculated age: 26"));
        assertTrue(prompt.contains("Family financial protection"));
        assertTrue(prompt.contains("20 years"));
        assertTrue(prompt.contains("LIFE"));
        assertTrue(prompt.contains("HD-TERM-001"));
        assertTrue(prompt.contains("Secure Term Plan"));
        assertTrue(prompt.contains("5000000"));
        assertTrue(prompt.contains("1250"));
    }

    @Test
    void shouldHandleMissingOptionalPreferences() {

        InsuranceRecommendationRequest request =
                new InsuranceRecommendationRequest(
                        null,
                        null,
                        null,
                        null
                );

        InsuranceProduct product = mock(InsuranceProduct.class);

        when(product.getProductCode()).thenReturn("HD-TERM-002");
        when(product.getPolicyName()).thenReturn("Family Protection");
        when(product.getPolicyType()).thenReturn("LIFE");
        when(product.getTermMonths()).thenReturn(120);
        when(product.getSumInsured()).thenReturn(BigDecimal.ZERO);
        when(product.getPremiumFrequency()).thenReturn("YEARLY");
        when(product.getPremiumAmount()).thenReturn(BigDecimal.ZERO);
        when(product.getMinEntryAge()).thenReturn(18);
        when(product.getMaxEntryAge()).thenReturn(60);

        String prompt = promptBuilder.buildUserPrompt(
                request,
                30,
                List.of(product)
        );

        assertTrue(prompt.contains("Insurance goals and preferences: Not provided"));
        assertTrue(prompt.contains("Preferred policy term: Not provided"));
        assertTrue(prompt.contains("Preferred insurance type: Not provided"));
    }

    @Test
    void shouldRejectNullRequest() {

        assertThrows(
                IllegalArgumentException.class,
                () -> promptBuilder.buildUserPrompt(
                        null,
                        26,
                        List.of(mock(InsuranceProduct.class))
                )
        );
    }

    @Test
    void shouldRejectEmptyEligibleProducts() {

        InsuranceRecommendationRequest request =
                new InsuranceRecommendationRequest(
                        null,
                        "Family protection",
                        null,
                        null
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> promptBuilder.buildUserPrompt(
                        request,
                        26,
                        List.of()
                )
        );
    }
}
