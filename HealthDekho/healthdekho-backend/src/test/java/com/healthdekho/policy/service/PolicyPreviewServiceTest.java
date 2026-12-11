package com.healthdekho.policy.service;

import com.healthdekho.persistence.entity.Customer;
import com.healthdekho.persistence.entity.InsuranceProduct;
import com.healthdekho.persistence.repository.customer.CustomerRepository;
import com.healthdekho.persistence.repository.policy.CustomerPolicyRepository;
import com.healthdekho.persistence.repository.product.InsuranceProductRepository;
import com.healthdekho.policy.validation.PolicyRegistrationValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@MockitoSettings(strictness = Strictness.LENIENT)
class PolicyPreviewServiceTest {
    private CustomerRepository customers;
    private InsuranceProductRepository products;
    private CustomerPolicyRepository policies;
    private PolicyRegistrationValidator validator;
    private PolicyCalculationService calculations;
    private PolicyPreviewService service;
    private Customer customer;
    private InsuranceProduct product;

    @BeforeEach
    void setUp() {
        customers = mock(CustomerRepository.class);
        products = mock(InsuranceProductRepository.class);
        policies = mock(CustomerPolicyRepository.class);
        validator = mock(PolicyRegistrationValidator.class);
        calculations = mock(PolicyCalculationService.class);
        service = new PolicyPreviewService(customers, products, policies, validator, calculations);
        customer = mock(Customer.class);
        product = mock(InsuranceProduct.class);
        when(customers.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.of(customer));
        when(products.findByProductCodeIgnoreCase("HLT-01")).thenReturn(Optional.of(product));
        when(product.getActive()).thenReturn(true);
        when(customer.getCustomerId()).thenReturn(1L);
        when(product.getProductId()).thenReturn(2L);
        when(policies.existsByCustomer_CustomerIdAndInsuranceProduct_ProductId(1L, 2L)).thenReturn(false);
    }

    @Test
    void shouldGeneratePreviewWithoutPersistingPolicy() {
        LocalDate start = LocalDate.now();
        LocalDate maturity = start.plusYears(1);
        when(customer.getFullName()).thenReturn("Test Customer");
        when(customer.getDateOfBirth()).thenReturn(LocalDate.of(1990, 1, 1));
        when(customer.getEmail()).thenReturn("user@example.com");
        when(customer.getPhone()).thenReturn("9999999999");
        when(product.getProductCode()).thenReturn("HLT-01");
        when(product.getPolicyName()).thenReturn("Health Plan");
        when(product.getPolicyType()).thenReturn("HEALTH");
        when(product.getTermMonths()).thenReturn(12);
        when(product.getPremiumFrequency()).thenReturn("MONTHLY");
        when(product.getPremiumAmount()).thenReturn(new BigDecimal("1000.00"));
        when(product.getSumInsured()).thenReturn(new BigDecimal("100000.00"));
        var calculation = new PolicyCalculationService.PolicyCalculationResult(
                maturity, 2, new BigDecimal("2000.00"),
                List.of(start.plusMonths(1), start.plusMonths(2)));
        when(calculations.calculatePolicy(product, start)).thenReturn(calculation);

        var result = service.generatePreview("user@example.com", "HLT-01");

        assertEquals("Test Customer", result.customerName());
        assertEquals("HLT-01", result.productCode());
        assertEquals(2, result.installmentCount());
        assertEquals(2, result.installmentSchedule().size());
        verify(policies, never()).save(any());
    }

    @Test
    void shouldReturnNotFoundForMissingCustomer() {
        when(customers.findByEmailIgnoreCase("missing@example.com")).thenReturn(Optional.empty());
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.generatePreview("missing@example.com", "HLT-01"));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void shouldReturnNotFoundForMissingProduct() {
        when(products.findByProductCodeIgnoreCase("UNKNOWN")).thenReturn(Optional.empty());
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.generatePreview("user@example.com", "UNKNOWN"));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void shouldRejectInactiveProduct() {
        when(product.getActive()).thenReturn(false);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.generatePreview("user@example.com", "HLT-01"));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void shouldRejectAlreadyRegisteredProduct() {
        when(policies.existsByCustomer_CustomerIdAndInsuranceProduct_ProductId(1L, 2L)).thenReturn(true);
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.generatePreview("user@example.com", "HLT-01"));
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    }
}
