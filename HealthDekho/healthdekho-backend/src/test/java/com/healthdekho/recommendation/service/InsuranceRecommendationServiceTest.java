
package com.healthdekho.recommendation.service;

import com.healthdekho.persistence.entity.PolicyRecommendation;
import com.healthdekho.persistence.entity.Customer;
import com.healthdekho.persistence.entity.InsuranceProduct;
import com.healthdekho.persistence.repository.customer.CustomerRepository;
import com.healthdekho.recommendation.dto.AiRecommendationResult;
import com.healthdekho.recommendation.dto.InsuranceRecommendationRequest;
import com.healthdekho.recommendation.dto.InsuranceRecommendationResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InsuranceRecommendationServiceTest {

    private CustomerRepository customerRepository;
    private CustomerDateOfBirthValidator dateOfBirthValidator;
    private CustomerAgeCalculator ageCalculator;
    private EligibleProductService eligibleProductService;
    private InsuranceRecommendationAiService aiService;
    private AiRecommendationPersistenceService persistenceService;

    private InsuranceRecommendationService recommendationService;

    @BeforeEach
    void setUp() {

        customerRepository = mock(CustomerRepository.class);
        dateOfBirthValidator = mock(CustomerDateOfBirthValidator.class);
        ageCalculator = mock(CustomerAgeCalculator.class);
        eligibleProductService = mock(EligibleProductService.class);
        aiService = mock(InsuranceRecommendationAiService.class);
        persistenceService = mock(AiRecommendationPersistenceService.class);

        recommendationService = new InsuranceRecommendationService(
                customerRepository,
                dateOfBirthValidator,
                ageCalculator,
                eligibleProductService,
                aiService,
                persistenceService
        );
    }

    @Test
    void shouldGenerateAndSaveRecommendationsSuccessfully() {

        Customer customer = mock(Customer.class);

        InsuranceProduct product = createProduct();

        InsuranceRecommendationRequest request =
                new InsuranceRecommendationRequest(
                        null,
                        "Looking for family protection",
                        "20 years",
                        "TERM"
                );

        LocalDate registeredDob = LocalDate.of(2000, 5, 10);

        AiRecommendationResult aiResult =
                new AiRecommendationResult(
                        List.of(
                                new AiRecommendationResult.RecommendedProduct(
                                        "HD-101",
                                        "Suitable for long-term family protection",
                                        "HIGH"
                                )
                        )
                );

        PolicyRecommendation savedRequest =
                mock(PolicyRecommendation.class);

        when(customerRepository.findByEmailIgnoreCase("customer@test.com"))
                .thenReturn(Optional.of(customer));

        when(customer.getCustomerId()).thenReturn(1001L);

        when(dateOfBirthValidator.resolveDateOfBirth(customer, request))
                .thenReturn(registeredDob);

        when(ageCalculator.calculateAge(registeredDob))
                .thenReturn(26);

        when(eligibleProductService.findEligibleProducts(1001L, 26))
                .thenReturn(List.of(product));

        when(aiService.generateRecommendations(
                request, 26, List.of(product)))
                .thenReturn(aiResult);

        when(persistenceService.saveRecommendations(
                customer, request, 26, aiResult, List.of(product)))
                .thenReturn(List.of(savedRequest));

        when(savedRequest.getRecommendationId())
                .thenReturn(6001L);

        InsuranceRecommendationResponse response =
                recommendationService.generateRecommendations(
                        "customer@test.com",
                        request
                );

        assertNotNull(response);
        assertEquals(List.of(6001L), response.recommendationIds());
        assertEquals(26, response.calculatedAge());
        assertEquals(1, response.recommendations().size());

        var recommendation = response.recommendations().get(0);

        assertEquals("HD-101", recommendation.productCode());
        assertEquals("Secure Family Plan", recommendation.policyName());
        assertEquals("TERM", recommendation.policyType());
        assertEquals(240, recommendation.termMonths());
        assertEquals(new BigDecimal("5000000"), recommendation.sumInsured());
        assertEquals("MONTHLY", recommendation.premiumFrequency());
        assertEquals(new BigDecimal("1500"), recommendation.premiumAmount());
        assertEquals(
                "Suitable for long-term family protection",
                recommendation.recommendationReason()
        );
        assertEquals("HIGH", recommendation.suitability());

        verify(customerRepository)
                .findByEmailIgnoreCase("customer@test.com");

        verify(aiService)
                .generateRecommendations(request, 26, List.of(product));

        verify(persistenceService)
                .saveRecommendations(
                        customer, request, 26, aiResult, List.of(product)
                );
    }

    @Test
    void shouldRejectMissingAuthenticatedEmail() {

        InsuranceRecommendationRequest request =
                new InsuranceRecommendationRequest(
                        null, "Family protection", null, null
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> recommendationService.generateRecommendations(
                        null, request
                )
        );

        verifyNoInteractions(customerRepository);
    }

    @Test
    void shouldRejectBlankAuthenticatedEmail() {

        InsuranceRecommendationRequest request =
                new InsuranceRecommendationRequest(
                        null, "Family protection", null, null
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> recommendationService.generateRecommendations(
                        " ", request
                )
        );

        verifyNoInteractions(customerRepository);
    }

    @Test
    void shouldRejectNullRequest() {

        assertThrows(
                IllegalArgumentException.class,
                () -> recommendationService.generateRecommendations(
                        "customer@test.com", null
                )
        );
    }

    @Test
    void shouldRejectRequestWithoutAnyPreference() {

        InsuranceRecommendationRequest request =
                new InsuranceRecommendationRequest(
                        null, null, " ", null
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> recommendationService.generateRecommendations(
                        "customer@test.com", request
                )
        );

        verifyNoInteractions(customerRepository);
    }

    @Test
    void shouldRejectUnknownCustomer() {

        InsuranceRecommendationRequest request =
                new InsuranceRecommendationRequest(
                        null, "Family protection", null, null
                );

        when(customerRepository.findByEmailIgnoreCase("unknown@test.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> recommendationService.generateRecommendations(
                        "unknown@test.com", request
                )
        );

        verifyNoInteractions(dateOfBirthValidator);
        verifyNoInteractions(aiService);
        verifyNoInteractions(persistenceService);
    }

    @Test
    void shouldReturnEmptyRecommendationsWhenNoProductsAreEligible() {

        Customer customer = mock(Customer.class);

        InsuranceRecommendationRequest request =
                new InsuranceRecommendationRequest(
                        null, "Family protection", null, null
                );

        LocalDate registeredDob = LocalDate.of(2000, 5, 10);

        AiRecommendationResult emptyResult =
                new AiRecommendationResult(List.of());

        when(customerRepository.findByEmailIgnoreCase("customer@test.com"))
                .thenReturn(Optional.of(customer));

        when(customer.getCustomerId()).thenReturn(1001L);

        when(dateOfBirthValidator.resolveDateOfBirth(customer, request))
                .thenReturn(registeredDob);

        when(ageCalculator.calculateAge(registeredDob))
                .thenReturn(26);

        when(eligibleProductService.findEligibleProducts(1001L, 26))
                .thenReturn(List.of());

        when(aiService.generateRecommendations(
                request, 26, List.of()))
                .thenReturn(emptyResult);

        when(persistenceService.saveRecommendations(
                customer, request, 26, emptyResult, List.of()))
                .thenReturn(List.of());

        InsuranceRecommendationResponse response =
                recommendationService.generateRecommendations(
                        "customer@test.com",
                        request
                );

        assertNotNull(response);
        assertTrue(response.recommendationIds().isEmpty());
        assertEquals(26, response.calculatedAge());
        assertTrue(response.recommendations().isEmpty());

        verify(persistenceService).saveRecommendations(
                customer, request, 26, emptyResult, List.of()
        );
    }

    private InsuranceProduct createProduct() {

        InsuranceProduct product = mock(InsuranceProduct.class);

        when(product.getProductCode()).thenReturn("HD-101");
        when(product.getPolicyName()).thenReturn("Secure Family Plan");
        when(product.getPolicyType()).thenReturn("TERM");
        when(product.getTermMonths()).thenReturn(240);
        when(product.getSumInsured())
                .thenReturn(new BigDecimal("5000000"));
        when(product.getPremiumFrequency()).thenReturn("MONTHLY");
        when(product.getPremiumAmount())
                .thenReturn(new BigDecimal("1500"));

        return product;
    }
}
