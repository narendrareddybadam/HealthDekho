
package com.healthdekho.policy.validation;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.healthdekho.persistence.entity.Customer;
import com.healthdekho.persistence.entity.InsuranceProduct;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PolicyRegistrationValidatorTest {

    private PolicyRegistrationValidator validator;

    @BeforeEach
    void setUp() {
        validator = new PolicyRegistrationValidator();
    }

    private Customer createCustomer(LocalDate dateOfBirth) {
        Customer customer = mock(Customer.class);

        when(customer.getDateOfBirth())
                .thenReturn(dateOfBirth);

        return customer;
    }

    private InsuranceProduct createProduct() {
        InsuranceProduct product = mock(InsuranceProduct.class);

        when(product.getTermMonths()).thenReturn(120);

        when(product.getPremiumAmount())
                .thenReturn(new BigDecimal("7500.00"));

        when(product.getSumInsured())
                .thenReturn(new BigDecimal("1500000.00"));

        when(product.getMinEntryAge()).thenReturn(21);

        when(product.getMaxEntryAge()).thenReturn(55);

        return product;
    }

    @Test
    void shouldAcceptValidCustomerAndProduct() {

        Customer customer = createCustomer(
                LocalDate.of(2000, 1, 1));

        InsuranceProduct product = createProduct();

        assertDoesNotThrow(
                () -> validator.validateCustomerAndProduct(
                        customer, product));
    }

    @Test
    void shouldAcceptMinimumEntryAge() {

        Customer customer = createCustomer(
                LocalDate.of(2005, 1, 1));

        InsuranceProduct product = createProduct();

        assertDoesNotThrow(
                () -> validator.validateAgeEligibility(
                        customer,
                        product,
                        LocalDate.of(2026, 1, 1)));
    }

    @Test
    void shouldAcceptMaximumEntryAge() {

        Customer customer = createCustomer(
                LocalDate.of(1971, 1, 1));

        InsuranceProduct product = createProduct();

        assertDoesNotThrow(
                () -> validator.validateAgeEligibility(
                        customer,
                        product,
                        LocalDate.of(2026, 1, 1)));
    }

    @Test
    void shouldRejectAgeBelowMinimum() {

        Customer customer = createCustomer(
                LocalDate.of(2006, 1, 1));

        InsuranceProduct product = createProduct();

        assertThrows(
                IllegalArgumentException.class,
                () -> validator.validateAgeEligibility(
                        customer,
                        product,
                        LocalDate.of(2026, 1, 1)));
    }

    @Test
    void shouldRejectAgeAboveMaximum() {

        Customer customer = createCustomer(
                LocalDate.of(1970, 1, 1));

        InsuranceProduct product = createProduct();

        assertThrows(
                IllegalArgumentException.class,
                () -> validator.validateAgeEligibility(
                        customer,
                        product,
                        LocalDate.of(2026, 1, 1)));
    }

    @Test
    void shouldRejectDateOfBirthAfterPolicyStartDate() {

        Customer customer = createCustomer(
                LocalDate.of(2027, 1, 1));

        InsuranceProduct product = createProduct();

        assertThrows(
                IllegalArgumentException.class,
                () -> validator.validateAgeEligibility(
                        customer,
                        product,
                        LocalDate.of(2026, 1, 1)));
    }

    @Test
    void shouldRejectMaturityDateBeforeStartDate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> validator.validatePolicyDates(
                        LocalDate.of(2026, 11, 20),
                        LocalDate.of(2026, 11, 19)));
    }

    @Test
    void shouldAcceptValidPolicyDates() {

        assertDoesNotThrow(
                () -> validator.validatePolicyDates(
                        LocalDate.of(2026, 11, 20),
                        LocalDate.of(2046, 11, 19)));
    }
}
