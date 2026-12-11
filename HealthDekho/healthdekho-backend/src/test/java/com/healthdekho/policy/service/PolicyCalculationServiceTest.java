
package com.healthdekho.policy.service;

import com.healthdekho.persistence.entity.InsuranceProduct;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PolicyCalculationServiceTest {

    private PolicyCalculationService calculationService;

    @BeforeEach
    void setUp() {
        calculationService = new PolicyCalculationService();
    }

    @Test
    void shouldGenerate240InstallmentsFor240MonthMonthlyPolicy() {

        InsuranceProduct product = mock(InsuranceProduct.class);

        when(product.getTermMonths()).thenReturn(240);
        when(product.getPremiumFrequency()).thenReturn("MONTHLY");
        when(product.getPremiumAmount())
                .thenReturn(new BigDecimal("1250.00"));

        LocalDate startDate = LocalDate.of(2026, 11, 20);

        PolicyCalculationService.PolicyCalculationResult result =
                calculationService.calculatePolicy(product, startDate);

        assertEquals(240, result.installmentCount());
        assertEquals(240, result.installmentDueDates().size());

        assertEquals(
                new BigDecimal("300000.00"),
                result.totalPremiumPayable()
        );

        assertEquals(
                LocalDate.of(2026, 11, 20),
                result.installmentDueDates().get(0)
        );

        assertEquals(
                LocalDate.of(2046, 10, 20),
                result.installmentDueDates().get(239)
        );

        assertEquals(
                LocalDate.of(2046, 11, 19),
                result.maturityDate()
        );
    }

    @Test
    void shouldGenerate12InstallmentsForYearlyPolicy() {

        InsuranceProduct product = mock(InsuranceProduct.class);

        when(product.getTermMonths()).thenReturn(144);
        when(product.getPremiumFrequency()).thenReturn("YEARLY");
        when(product.getPremiumAmount())
                .thenReturn(new BigDecimal("5000.00"));

        PolicyCalculationService.PolicyCalculationResult result =
                calculationService.calculatePolicy(
                        product,
                        LocalDate.of(2026, 1, 1)
                );

        assertEquals(12, result.installmentCount());
        assertEquals(12, result.installmentDueDates().size());

        assertEquals(
                new BigDecimal("60000.00"),
                result.totalPremiumPayable()
        );
    }
}
