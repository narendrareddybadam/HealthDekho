
package com.healthdekho.recommendation.service;

import com.healthdekho.persistence.entity.CustomerPolicy;
import com.healthdekho.persistence.entity.InsuranceProduct;
import com.healthdekho.persistence.repository.policy.CustomerPolicyRepository;
import com.healthdekho.persistence.repository.product.InsuranceProductRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class EligibleProductServiceTest {

    @Mock
    private InsuranceProductRepository insuranceProductRepository;

    @Mock
    private CustomerPolicyRepository customerPolicyRepository;

    @InjectMocks
    private EligibleProductService eligibleProductService;

    private InsuranceProduct eligibleProduct;
    private InsuranceProduct underAgeProduct;
    private InsuranceProduct overAgeProduct;
    private InsuranceProduct alreadyRegisteredProduct;

    @BeforeEach
    void setUp() {

        eligibleProduct = createProduct(201L, 18, 60);

        underAgeProduct = createProduct(202L, 30, 60);

        overAgeProduct = createProduct(203L, 18, 24);

        alreadyRegisteredProduct = createProduct(204L, 18, 60);
    }

    @Test
    void shouldReturnOnlyAgeEligibleProducts() {

        when(customerPolicyRepository
                .findByCustomer_CustomerId(1001L))
                .thenReturn(List.of());

        when(insuranceProductRepository.findByActiveTrue())
                .thenReturn(List.of(
                        eligibleProduct,
                        underAgeProduct,
                        overAgeProduct
                ));

        List<InsuranceProduct> result =
                eligibleProductService.findEligibleProducts(1001L, 25);

        assertEquals(1, result.size());
        assertEquals(201L, result.get(0).getProductId());
    }

    @Test
    void shouldIncludeProductsAtMinimumAgeBoundary() {

        when(customerPolicyRepository
                .findByCustomer_CustomerId(1001L))
                .thenReturn(List.of());

        when(insuranceProductRepository.findByActiveTrue())
                .thenReturn(List.of(eligibleProduct));

        List<InsuranceProduct> result =
                eligibleProductService.findEligibleProducts(1001L, 18);

        assertEquals(1, result.size());
    }

    @Test
    void shouldIncludeProductsAtMaximumAgeBoundary() {

        when(customerPolicyRepository
                .findByCustomer_CustomerId(1001L))
                .thenReturn(List.of());

        when(insuranceProductRepository.findByActiveTrue())
                .thenReturn(List.of(eligibleProduct));

        List<InsuranceProduct> result =
                eligibleProductService.findEligibleProducts(1001L, 60);

        assertEquals(1, result.size());
    }

    @Test
    void shouldExcludeAlreadyRegisteredProducts() {

        CustomerPolicy existingPolicy = mock(CustomerPolicy.class);

        when(existingPolicy.getInsuranceProduct())
                .thenReturn(alreadyRegisteredProduct);

        when(customerPolicyRepository
                .findByCustomer_CustomerId(1001L))
                .thenReturn(List.of(existingPolicy));

        when(insuranceProductRepository.findByActiveTrue())
                .thenReturn(List.of(
                        eligibleProduct,
                        alreadyRegisteredProduct
                ));

        List<InsuranceProduct> result =
                eligibleProductService.findEligibleProducts(1001L, 25);

        assertEquals(1, result.size());
        assertEquals(201L, result.get(0).getProductId());
    }

    private InsuranceProduct createProduct(
            Long productId,
            int minimumAge,
            int maximumAge) {

        InsuranceProduct product = mock(InsuranceProduct.class);

        when(product.getProductId()).thenReturn(productId);

        when(product.getMinEntryAge())
                .thenReturn(minimumAge);

        when(product.getMaxEntryAge())
                .thenReturn(maximumAge);

        return product;
    }
}
