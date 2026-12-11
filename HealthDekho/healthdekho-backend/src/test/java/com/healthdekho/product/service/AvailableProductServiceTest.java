package com.healthdekho.product.service;

import com.healthdekho.persistence.entity.Customer;
import com.healthdekho.persistence.entity.CustomerPolicy;
import com.healthdekho.persistence.entity.InsuranceProduct;
import com.healthdekho.persistence.repository.customer.CustomerRepository;
import com.healthdekho.persistence.repository.policy.CustomerPolicyRepository;
import com.healthdekho.persistence.repository.product.InsuranceProductRepository;
import com.healthdekho.product.dto.AvailableProductResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AvailableProductServiceTest {
    @Mock private CustomerRepository customerRepository;
    @Mock private CustomerPolicyRepository customerPolicyRepository;
    @Mock private InsuranceProductRepository insuranceProductRepository;
    @InjectMocks private AvailableProductService service;
    private Customer customer;

    @BeforeEach void setUp() { customer = mock(Customer.class); }

    private void stubValidCustomer() {
        when(customerRepository.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.of(customer));
        when(customer.getDateOfBirth()).thenReturn(LocalDate.now().minusYears(30));
        when(customer.getCustomerId()).thenReturn(10L);
        when(customerPolicyRepository.findByCustomer_CustomerId(10L)).thenReturn(List.of());
    }
    private InsuranceProduct product(long id) {
        InsuranceProduct p = mock(InsuranceProduct.class);
        when(p.getProductId()).thenReturn(id);
        return p;
    }
    private void age(InsuranceProduct p, Integer min, Integer max) {
        when(p.getMinEntryAge()).thenReturn(min);
        when(p.getMaxEntryAge()).thenReturn(max);
    }
    private void response(InsuranceProduct p, String code) {
        when(p.getProductCode()).thenReturn(code);
        when(p.getPolicyName()).thenReturn("Health Secure " + code);
        when(p.getPolicyType()).thenReturn("HEALTH");
        when(p.getTermMonths()).thenReturn(120);
        when(p.getSumInsured()).thenReturn(new BigDecimal("500000.00"));
        when(p.getPremiumFrequency()).thenReturn("MONTHLY");
        when(p.getPremiumAmount()).thenReturn(new BigDecimal("1500.00"));
    }

    @Test void shouldReturnEligibleProductsForValidCustomer() {
        stubValidCustomer(); InsuranceProduct p=product(1); age(p,18,60); response(p,"HD001");
        when(insuranceProductRepository.findByActiveTrue()).thenReturn(List.of(p));
        List<AvailableProductResponse> result=service.getAvailableProducts("user@example.com");
        assertEquals(1,result.size()); assertEquals("HD001",result.get(0).productCode());
        assertEquals("Health Secure HD001",result.get(0).policyName());
        assertEquals(0,new BigDecimal("500000.00").compareTo(result.get(0).sumInsured()));
    }
    @Test void shouldReturnEmptyListWhenNoProductsAreAvailable() {
        stubValidCustomer(); when(insuranceProductRepository.findByActiveTrue()).thenReturn(List.of());
        assertTrue(service.getAvailableProducts("user@example.com").isEmpty());
    }
    @Test void shouldThrowWhenCustomerDoesNotExist() {
        when(customerRepository.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.empty());
        assertThrows(UsernameNotFoundException.class,()->service.getAvailableProducts("user@example.com"));
        verifyNoInteractions(customerPolicyRepository,insuranceProductRepository);
    }
    @Test void shouldThrowWhenDateOfBirthIsNull() {
        when(customerRepository.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.of(customer));
        when(customer.getDateOfBirth()).thenReturn(null);
        assertThrows(IllegalArgumentException.class,()->service.getAvailableProducts("user@example.com"));
        verifyNoInteractions(customerPolicyRepository,insuranceProductRepository);
    }
    @Test void shouldThrowWhenDateOfBirthIsInFuture() {
        when(customerRepository.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.of(customer));
        when(customer.getDateOfBirth()).thenReturn(LocalDate.now().plusDays(1));
        assertThrows(IllegalArgumentException.class,()->service.getAvailableProducts("user@example.com"));
        verifyNoInteractions(customerPolicyRepository,insuranceProductRepository);
    }
    @Test void shouldExcludeProductsAlreadyRegisteredByCustomer() {
        stubValidCustomer(); InsuranceProduct registered=product(1), fresh=product(2); age(fresh,18,60); response(fresh,"HD002");
        CustomerPolicy policy=mock(CustomerPolicy.class); when(policy.getInsuranceProduct()).thenReturn(registered);
        when(customerPolicyRepository.findByCustomer_CustomerId(10L)).thenReturn(List.of(policy));
        when(insuranceProductRepository.findByActiveTrue()).thenReturn(List.of(registered,fresh));
        List<AvailableProductResponse> result=service.getAvailableProducts("user@example.com");
        assertEquals(1,result.size()); assertEquals("HD002",result.get(0).productCode());
    }
    @Test void shouldExcludeProductsOutsideCustomerAgeRange() {
        stubValidCustomer(); InsuranceProduct young=product(1), old=product(2), eligible=product(3);
        age(young,35,60); age(old,18,29); age(eligible,18,60); response(eligible,"HD003");
        when(insuranceProductRepository.findByActiveTrue()).thenReturn(List.of(young,old,eligible));
        List<AvailableProductResponse> result=service.getAvailableProducts("user@example.com");
        assertEquals(1,result.size()); assertEquals("HD003",result.get(0).productCode());
    }
    @Test void shouldIncludeProductsAtMinimumAndMaximumAgeBoundaries() {
        stubValidCustomer(); InsuranceProduct min=product(1), max=product(2);
        age(min,30,40); age(max,18,30); response(min,"HD001"); response(max,"HD002");
        when(insuranceProductRepository.findByActiveTrue()).thenReturn(List.of(min,max));
        List<AvailableProductResponse> result=service.getAvailableProducts("user@example.com");
        assertEquals(2,result.size());
    }
    @Test void shouldExcludeProductsWithInvalidAgeLimits() {
        stubValidCustomer(); InsuranceProduct a=product(1),b=product(2),c=product(3),d=product(4);
        age(a,null,60); age(b,18,null); age(c,-1,60); age(d,60,30);
        when(insuranceProductRepository.findByActiveTrue()).thenReturn(List.of(a,b,c,d));
        assertTrue(service.getAvailableProducts("user@example.com").isEmpty());
    }
}
