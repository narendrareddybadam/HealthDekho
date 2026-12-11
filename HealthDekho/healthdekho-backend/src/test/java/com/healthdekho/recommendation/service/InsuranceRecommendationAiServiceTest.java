
package com.healthdekho.recommendation.service;

import com.healthdekho.persistence.entity.InsuranceProduct;
import com.healthdekho.recommendation.dto.AiRecommendationResult;
import com.healthdekho.recommendation.dto.InsuranceRecommendationRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InsuranceRecommendationAiServiceTest {

    private ChatClient chatClient;
    private InsuranceRecommendationAiService aiService;

    @BeforeEach
    void setUp() {

        ChatClient.Builder chatClientBuilder = mock(ChatClient.Builder.class);

        chatClient = mock(ChatClient.class);

        when(chatClientBuilder.build()).thenReturn(chatClient);

        aiService = new InsuranceRecommendationAiService(
                chatClientBuilder,
                new InsuranceRecommendationPromptBuilder()
        );
    }

    @Test
    void shouldAcceptOnlyEligibleProducts() {

        AiRecommendationResult aiResult = new AiRecommendationResult(
                List.of(
                        new AiRecommendationResult.RecommendedProduct(
                                "HD-TERM-001",
                                "Provides family protection",
                                "HIGH"
                        ),
                        new AiRecommendationResult.RecommendedProduct(
                                "UNKNOWN-999",
                                "Unknown product",
                                "MEDIUM"
                        )
                )
        );

        List<InsuranceProduct> eligibleProducts =
                List.of(createProduct("HD-TERM-001"));

        AiRecommendationResult result =
                aiService.validateAiRecommendations(
                        aiResult,
                        eligibleProducts
                );

        assertEquals(1, result.recommendations().size());

        assertEquals(
                "HD-TERM-001",
                result.recommendations().get(0).productCode()
        );

        assertEquals(
                "HIGH",
                result.recommendations().get(0).suitability()
        );
    }

    @Test
    void shouldRemoveDuplicateRecommendations() {

        AiRecommendationResult aiResult = new AiRecommendationResult(
                List.of(
                        new AiRecommendationResult.RecommendedProduct(
                                "HD-TERM-001",
                                "First reason",
                                "HIGH"
                        ),
                        new AiRecommendationResult.RecommendedProduct(
                                "HD-TERM-001",
                                "Duplicate reason",
                                "MEDIUM"
                        )
                )
        );

        AiRecommendationResult result =
                aiService.validateAiRecommendations(
                        aiResult,
                        List.of(createProduct("HD-TERM-001"))
                );

        assertEquals(1, result.recommendations().size());

        assertEquals(
                "First reason",
                result.recommendations().get(0).recommendationReason()
        );
    }

    @Test
    void shouldRejectRecommendationsWithMissingReason() {

        AiRecommendationResult aiResult = new AiRecommendationResult(
                List.of(
                        new AiRecommendationResult.RecommendedProduct(
                                "HD-TERM-001",
                                " ",
                                "HIGH"
                        )
                )
        );

        AiRecommendationResult result =
                aiService.validateAiRecommendations(
                        aiResult,
                        List.of(createProduct("HD-TERM-001"))
                );

        assertTrue(result.recommendations().isEmpty());
    }

    @Test
    void shouldRejectRecommendationsWithMissingSuitability() {

        AiRecommendationResult aiResult = new AiRecommendationResult(
                List.of(
                        new AiRecommendationResult.RecommendedProduct(
                                "HD-TERM-001",
                                "Provides family protection",
                                null
                        )
                )
        );

        AiRecommendationResult result =
                aiService.validateAiRecommendations(
                        aiResult,
                        List.of(createProduct("HD-TERM-001"))
                );

        assertTrue(result.recommendations().isEmpty());
    }

    @Test
    void shouldRejectUnsupportedSuitability() {

        AiRecommendationResult aiResult = new AiRecommendationResult(
                List.of(
                        new AiRecommendationResult.RecommendedProduct(
                                "HD-TERM-001",
                                "Provides family protection",
                                "VERY HIGH"
                        )
                )
        );

        AiRecommendationResult result =
                aiService.validateAiRecommendations(
                        aiResult,
                        List.of(createProduct("HD-TERM-001"))
                );

        assertTrue(result.recommendations().isEmpty());
    }

    @Test
    void shouldNormalizeSuitabilityToUppercase() {

        AiRecommendationResult aiResult = new AiRecommendationResult(
                List.of(
                        new AiRecommendationResult.RecommendedProduct(
                                "HD-TERM-001",
                                "Provides family protection",
                                "high"
                        )
                )
        );

        AiRecommendationResult result =
                aiService.validateAiRecommendations(
                        aiResult,
                        List.of(createProduct("HD-TERM-001"))
                );

        assertEquals(
                "HIGH",
                result.recommendations().get(0).suitability()
        );
    }

    @Test
    void shouldReturnEmptyResultForNullAiResponse() {

        AiRecommendationResult result =
                aiService.validateAiRecommendations(
                        null,
                        List.of(createProduct("HD-TERM-001"))
                );

        assertTrue(result.recommendations().isEmpty());
    }

    @Test
    void shouldNotCallClaudeWhenNoEligibleProductsExist() {

        InsuranceRecommendationRequest request =
                new InsuranceRecommendationRequest(
                        null,
                        "Family protection",
                        null,
                        null
                );

        AiRecommendationResult result =
                aiService.generateRecommendations(
                        request,
                        26,
                        List.of()
                );

        assertTrue(result.recommendations().isEmpty());

        verify(chatClient, never()).prompt();
    }

    @Test
    void shouldRejectNullRequest() {

        assertThrows(
                IllegalArgumentException.class,
                () -> aiService.generateRecommendations(
                        null,
                        26,
                        List.of(createProduct("HD-TERM-001"))
                )
        );

        verify(chatClient, never()).prompt();
    }

    @Test
    void shouldRejectNullEligibleProducts() {

        InsuranceRecommendationRequest request =
                new InsuranceRecommendationRequest(
                        null,
                        "Family protection",
                        null,
                        null
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> aiService.generateRecommendations(
                        request,
                        26,
                        null
                )
        );

        verify(chatClient, never()).prompt();
    }

    private InsuranceProduct createProduct(String productCode) {

        InsuranceProduct product = mock(InsuranceProduct.class);

        when(product.getProductCode()).thenReturn(productCode);

        return product;
    }
}
