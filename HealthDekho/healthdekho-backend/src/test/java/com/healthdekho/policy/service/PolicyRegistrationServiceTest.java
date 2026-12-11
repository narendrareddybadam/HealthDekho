
package com.healthdekho.policy.service;

import com.healthdekho.persistence.entity.Customer;
import com.healthdekho.persistence.entity.CustomerPolicy;
import com.healthdekho.persistence.entity.InsuranceProduct;
import com.healthdekho.persistence.entity.PremiumInstallment;
import com.healthdekho.persistence.repository.customer.CustomerRepository;
import com.healthdekho.persistence.repository.payment.PremiumInstallmentRepository;
import com.healthdekho.persistence.repository.policy.CustomerPolicyRepository;
import com.healthdekho.persistence.repository.product.InsuranceProductRepository;
import com.healthdekho.policy.validation.PolicyRegistrationValidator;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class PolicyRegistrationServiceTest {

    @Test
    void shouldGenerateAndSave240InstallmentsForMonthlyPolicy() {

        // Arrange: Mock repository dependencies.
        CustomerRepository customerRepository =
                mock(CustomerRepository.class);

        InsuranceProductRepository productRepository =
                mock(InsuranceProductRepository.class);

        CustomerPolicyRepository policyRepository =
                mock(CustomerPolicyRepository.class);

        PremiumInstallmentRepository installmentRepository =
                mock(PremiumInstallmentRepository.class);

        PolicyRegistrationValidator validator =
                mock(PolicyRegistrationValidator.class);

        PolicyNumberGenerator policyNumberGenerator =
                mock(PolicyNumberGenerator.class);

        // Use the REAL calculation service.
        PolicyCalculationService calculationService =
                new PolicyCalculationService();

        // Mock customer.
        Customer customer = mock(Customer.class);

        when(customerRepository.findByEmailIgnoreCase("test@example.com"))
                .thenReturn(Optional.of(customer));

        when(customer.getCustomerId()).thenReturn(1001L);

        // Mock a 240-month monthly insurance product.
        InsuranceProduct product = mock(InsuranceProduct.class);

        when(productRepository.findByProductCodeIgnoreCase("HD-TEST-240"))
                .thenReturn(Optional.of(product));

        when(product.getActive()).thenReturn(true);
        when(product.getProductId()).thenReturn(9001L);
        when(product.getTermMonths()).thenReturn(240);
        when(product.getPremiumFrequency()).thenReturn("MONTHLY");
        when(product.getPremiumAmount()).thenReturn(
                new BigDecimal("1250.00"));
        when(product.getSumInsured()).thenReturn(
                new BigDecimal("500000.00"));
        when(product.getPolicyName()).thenReturn("Test Monthly Policy");
        when(product.getPolicyType()).thenReturn("SAVINGS");

        when(policyRepository
                .existsByCustomer_CustomerIdAndInsuranceProduct_ProductId(
                        1001L, 9001L))
                .thenReturn(false);

        when(policyNumberGenerator.generatePolicyNumber())
                .thenReturn("HDP-TEST-240");

        when(policyRepository.save(any(CustomerPolicy.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // Capture everything passed to saveAll().
        AtomicReference<Iterable<PremiumInstallment>> savedInstallments =
                new AtomicReference<>();

        when(installmentRepository.saveAll(any()))
                .thenAnswer(invocation -> {
                    Iterable<PremiumInstallment> installments =
                            invocation.getArgument(0);

                    savedInstallments.set(installments);

                    return StreamSupport.stream(
                            installments.spliterator(), false
                    ).toList();
                });

        PolicyRegistrationService service =
                new PolicyRegistrationService(
                        customerRepository,
                        productRepository,
                        policyRepository,
                        installmentRepository,
                        validator,
                        calculationService,
                        policyNumberGenerator
                );

        // Act: Register the policy.
        var response = service.registerPolicy(
                "test@example.com",
                "HD-TEST-240"
        );

        // Assert: Registration calculates 240 installments.
        assertEquals(240, response.installmentCount());

        // Assert: Exactly 240 installments reach saveAll().
        assertNotNull(savedInstallments.get());

        List<PremiumInstallment> actualInstallments =
                StreamSupport.stream(
                        savedInstallments.get().spliterator(), false
                ).toList();

        assertEquals(240, actualInstallments.size());

        // Assert: First installment.
        assertEquals(
                1,
                actualInstallments.get(0).getInstallmentNumber()
        );

        // Assert: Last installment.
        assertEquals(
                240,
                actualInstallments.get(239).getInstallmentNumber()
        );

        // Assert: Every installment has the expected premium.
        assertTrue(actualInstallments.stream().allMatch(
                installment -> installment.getScheduledAmount()
                        .compareTo(new BigDecimal("1250.00")) == 0
        ));

        // Assert: All installments initially remain unpaid.
        assertTrue(actualInstallments.stream().allMatch(
                installment -> installment.getPaidAmount()
                        .compareTo(BigDecimal.ZERO) == 0
        ));

        assertTrue(actualInstallments.stream().allMatch(
                installment -> "PENDING".equals(
                        installment.getPaymentStatus())
        ));

        verify(installmentRepository, times(1))
                .saveAll(any());
    }
}
