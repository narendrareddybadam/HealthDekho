
package com.healthdekho.recommendation.service;

import com.healthdekho.persistence.entity.Customer;
import com.healthdekho.recommendation.dto.InsuranceRecommendationRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CustomerDateOfBirthValidatorTest {

    private CustomerDateOfBirthValidator validator;
    private Customer customer;

    @BeforeEach
    void setUp() {
        validator = new CustomerDateOfBirthValidator();
        customer = mock(Customer.class);

        when(customer.getDateOfBirth())
                .thenReturn(LocalDate.of(1990, 4, 15));
    }

    @Test
    void shouldUseRegisteredDobWhenSubmittedDobIsNull() {

        InsuranceRecommendationRequest request =
                new InsuranceRecommendationRequest(
                        null, "Family protection", null, null
                );

        LocalDate result =
                validator.resolveDateOfBirth(customer, request);

        assertEquals(LocalDate.of(1990, 4, 15), result);
    }

    @Test
    void shouldAcceptMatchingSubmittedDob() {

        InsuranceRecommendationRequest request =
                new InsuranceRecommendationRequest(
                        LocalDate.of(1990, 4, 15),
                        "Family protection",
                        null,
                        null
                );

        LocalDate result =
                validator.resolveDateOfBirth(customer, request);

        assertEquals(LocalDate.of(1990, 4, 15), result);
    }

    @Test
    void shouldRejectMismatchedSubmittedDob() {

        InsuranceRecommendationRequest request =
                new InsuranceRecommendationRequest(
                        LocalDate.of(2000, 4, 15),
                        "Family protection",
                        null,
                        null
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> validator.resolveDateOfBirth(customer, request)
        );
    }

    @Test
    void shouldRejectFutureSubmittedDob() {

        InsuranceRecommendationRequest request =
                new InsuranceRecommendationRequest(
                        LocalDate.now().plusDays(1),
                        "Family protection",
                        null,
                        null
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> validator.resolveDateOfBirth(customer, request)
        );
    }

    @Test
    void shouldRejectMissingRegisteredDob() {

        when(customer.getDateOfBirth()).thenReturn(null);

        InsuranceRecommendationRequest request =
                new InsuranceRecommendationRequest(
                        null, "Family protection", null, null
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> validator.resolveDateOfBirth(customer, request)
        );
    }

    @Test
    void shouldRejectNullCustomer() {

        InsuranceRecommendationRequest request =
                new InsuranceRecommendationRequest(
                        null, "Family protection", null, null
                );

        assertThrows(
                IllegalArgumentException.class,
                () -> validator.resolveDateOfBirth(null, request)
        );
    }

    @Test
    void shouldRejectNullRequest() {

        assertThrows(
                IllegalArgumentException.class,
                () -> validator.resolveDateOfBirth(customer, null)
        );
    }
}
