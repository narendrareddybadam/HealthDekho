package com.healthdekho.recommendation.service;

import com.healthdekho.persistence.entity.Customer;
import com.healthdekho.persistence.entity.InsuranceProduct;
import com.healthdekho.persistence.entity.PolicyRecommendation;
import com.healthdekho.persistence.repository.recommendation.PolicyRecommendationRepository;
import com.healthdekho.recommendation.dto.AiRecommendationResult;
import com.healthdekho.recommendation.dto.InsuranceRecommendationRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

class AiRecommendationPersistenceServiceTest {
    private PolicyRecommendationRepository repository;
    private AiRecommendationPersistenceService service;
    private Customer customer;
    private InsuranceProduct product;

    @BeforeEach void setUp() {
        repository = mock(PolicyRecommendationRepository.class);
        customer = mock(Customer.class);
        product = mock(InsuranceProduct.class);
        when(product.getProductCode()).thenReturn("HD-HEALTH-001");
        service = new AiRecommendationPersistenceService(repository, "bedrock-model-id");
        when(repository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test void savesOneTrainerSchemaRowPerRecommendation() {
        var request = new InsuranceRecommendationRequest(null, "Family protection", "20 years", "HEALTH");
        var ai = new AiRecommendationResult(List.of(
                new AiRecommendationResult.RecommendedProduct("HD-HEALTH-001", "Family health cover", "HIGH")));
        List<PolicyRecommendation> saved = service.saveRecommendations(customer, request, 36, ai, List.of(product));
        assertEquals(1, saved.size());
        assertEquals("Family protection", saved.get(0).getCustomerGoal());
        assertEquals(36, saved.get(0).getCustomerAge());
        assertEquals("Family health cover", saved.get(0).getRecommendationReason());
        assertEquals("Suitability: HIGH", saved.get(0).getSuitabilityDescription());
        verify(repository).saveAll(anyList());
    }

    @Test void supportsEmptyRecommendationListWithoutDatabaseWrite() {
        var request = new InsuranceRecommendationRequest(null, null, null, null);
        var ai = new AiRecommendationResult(List.of());
        assertTrue(service.saveRecommendations(customer, request, 36, ai, List.of(product)).isEmpty());
        verify(repository, never()).saveAll(anyList());
    }

    @Test void rejectsUnknownProduct() {
        var request = new InsuranceRecommendationRequest(null, "Goal", null, null);
        var ai = new AiRecommendationResult(List.of(
                new AiRecommendationResult.RecommendedProduct("UNKNOWN", "Reason", "HIGH")));
        assertThrows(IllegalArgumentException.class,
                () -> service.saveRecommendations(customer, request, 36, ai, List.of(product)));
        verify(repository, never()).saveAll(anyList());
    }

    @Test void rejectsDuplicateProduct() {
        var request = new InsuranceRecommendationRequest(null, "Goal", null, null);
        var ai = new AiRecommendationResult(List.of(
                new AiRecommendationResult.RecommendedProduct("HD-HEALTH-001", "First", "HIGH"),
                new AiRecommendationResult.RecommendedProduct("HD-HEALTH-001", "Second", "MEDIUM")));
        assertThrows(IllegalArgumentException.class,
                () -> service.saveRecommendations(customer, request, 36, ai, List.of(product)));
        verify(repository, never()).saveAll(anyList());
    }

    @Test void rejectsUnsupportedSuitability() {
        var request = new InsuranceRecommendationRequest(null, "Goal", null, null);
        var ai = new AiRecommendationResult(List.of(
                new AiRecommendationResult.RecommendedProduct("HD-HEALTH-001", "Reason", "VERY HIGH")));
        assertThrows(IllegalArgumentException.class,
                () -> service.saveRecommendations(customer, request, 36, ai, List.of(product)));
        verify(repository, never()).saveAll(anyList());
    }
}
