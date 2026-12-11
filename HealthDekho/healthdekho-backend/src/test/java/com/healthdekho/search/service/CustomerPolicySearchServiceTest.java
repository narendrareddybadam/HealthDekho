
package com.healthdekho.search.service;

import com.healthdekho.persistence.entity.Customer;
import com.healthdekho.persistence.entity.CustomerPolicy;
import com.healthdekho.persistence.entity.InsuranceProduct;
import com.healthdekho.persistence.entity.PremiumInstallment;
import com.healthdekho.persistence.repository.payment.PremiumInstallmentRepository;
import com.healthdekho.persistence.repository.policy.CustomerPolicyRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerPolicySearchServiceTest {

    @Mock
    private CustomerPolicyRepository policies;

    @Mock
    private PremiumInstallmentRepository installments;

    @InjectMocks
    private CustomerPolicySearchService service;

    private CustomerPolicy policy(long id) {

        Customer customer = mock(Customer.class);

        when(customer.getFullName())
                .thenReturn("Alex Kumar");

        when(customer.getDateOfBirth())
                .thenReturn(LocalDate.of(1990, 1, 1));

        InsuranceProduct product = mock(InsuranceProduct.class);

        when(product.getPolicyName())
                .thenReturn("Health Secure");

        when(product.getPolicyType())
                .thenReturn("HEALTH");

        CustomerPolicy policy = mock(CustomerPolicy.class);

        when(policy.getPolicyId())
                .thenReturn(id);

        when(policy.getPolicyNumber())
                .thenReturn("POL-" + id);

        when(policy.getCustomer())
                .thenReturn(customer);

        when(policy.getInsuranceProduct())
                .thenReturn(product);

        when(policy.getStartDate())
                .thenReturn(LocalDate.of(2025, 1, 1));

        when(policy.getMaturityDate())
                .thenReturn(LocalDate.of(2035, 1, 1));

        when(policy.getTotalPremiumPayable())
                .thenReturn(new BigDecimal("12000.00"));

        return policy;
    }

    private PremiumInstallment installment(
            String scheduled,
            String paid,
            CustomerPolicy policy
    ) {

        PremiumInstallment installment =
                mock(PremiumInstallment.class);

        when(installment.getCustomerPolicy())
                .thenReturn(policy);

        when(installment.getScheduledAmount())
                .thenReturn(new BigDecimal(scheduled));

        when(installment.getPaidAmount())
                .thenReturn(new BigDecimal(paid));

        return installment;
    }

    @Test
    void shouldSearchByPolicyIdentifier() {

        CustomerPolicy policy = policy(1);

        when(policies.findByPolicyNumberIgnoreCase("POL-1"))
                .thenReturn(Optional.of(policy));

        when(installments.findAllForPolicies(List.of(1L)))
                .thenReturn(List.of());

        var result = service.searchPolicies(
                " POL-1 ", null, null, 0, 10
        );

        assertEquals(1, result.totalElements());

        assertEquals(
                "POL-1",
                result.content().get(0).policyIdentifier()
        );
    }

    @Test
    void shouldSearchByPolicyIdentifierAndDateOfBirth() {

        CustomerPolicy policy = policy(2);

        LocalDate dob = LocalDate.of(1990, 1, 1);

        when(policies.findByPolicyNumberIgnoreCaseAndCustomer_DateOfBirth(
                "POL-2", dob
        )).thenReturn(Optional.of(policy));

        when(installments.findAllForPolicies(List.of(2L)))
                .thenReturn(List.of());

        var result = service.searchPolicies(
                "POL-2", null, dob, 0, 10
        );

        assertEquals(1, result.content().size());
    }

    @Test
    void shouldSearchByCustomerName() {

        CustomerPolicy policy = policy(3);

        when(policies.findByCustomer_FullNameContainingIgnoreCase(
                eq("Alex"), any()
        )).thenReturn(
                new PageImpl<>(
                        List.of(policy),
                        PageRequest.of(0, 10),
                        1
                )
        );

        when(installments.findAllForPolicies(List.of(3L)))
                .thenReturn(List.of());

        var result = service.searchPolicies(
                null, "Alex", null, 0, 10
        );

        assertEquals(
                "Alex Kumar",
                result.content().get(0).customerName()
        );
    }

    @Test
    void shouldReturnEmptyPageWhenNoPolicyMatches() {

        when(policies.findByPolicyNumberIgnoreCase("MISSING"))
                .thenReturn(Optional.empty());

        var result = service.searchPolicies(
                "MISSING", null, null, 0, 10
        );

        assertTrue(result.content().isEmpty());

        assertEquals(0, result.totalElements());

        verifyNoInteractions(installments);
    }

    @Test
    void shouldCalculatePaidAndRemainingPremium() {

        CustomerPolicy policy = policy(4);

        when(policies.findByPolicyNumberIgnoreCase("POL-4"))
                .thenReturn(Optional.of(policy));

        PremiumInstallment installment =
                installment("6000.00", "2000.00", policy);

        // Keep the installment within its grace period.
        // This allows the service to return PARTIALLY_PAID.
        when(installment.getGracePeriodEndDate())
                .thenReturn(LocalDate.now().plusDays(1));

        when(installments.findAllForPolicies(List.of(4L)))
                .thenReturn(List.of(installment));

        var result = service.searchPolicies(
                "POL-4", null, null, 0, 10
        ).content().get(0);

        assertEquals(
                0,
                new BigDecimal("2000.00")
                        .compareTo(result.totalPremiumPaid())
        );

        assertEquals(
                0,
                new BigDecimal("10000.00")
                        .compareTo(result.remainingPremium())
        );

        assertEquals(
                "PARTIALLY_PAID",
                result.premiumPaymentStatus()
        );
    }

    @Test
    void shouldReturnPaidWhenAllInstallmentsArePaid() {

        CustomerPolicy policy = policy(5);

        when(policies.findByPolicyNumberIgnoreCase("POL-5"))
                .thenReturn(Optional.of(policy));

        PremiumInstallment installment =
                installment("1000.00", "1000.00", policy);

        // No grace-period stubbing is required here.
        // The service returns PAID before checking overdue status.

        when(installments.findAllForPolicies(List.of(5L)))
                .thenReturn(List.of(installment));

        var result = service.searchPolicies(
                "POL-5", null, null, 0, 10
        ).content().get(0);

        assertEquals(
                "PAID",
                result.premiumPaymentStatus()
        );
    }

    @Test
    void shouldRejectNegativePage() {

        assertThrows(
                ResponseStatusException.class,
                () -> service.searchPolicies(
                        "POL-1", null, null, -1, 10
                )
        );
    }

    @Test
    void shouldRejectPageSizeAboveFifty() {

        assertThrows(
                ResponseStatusException.class,
                () -> service.searchPolicies(
                        "POL-1", null, null, 0, 51
                )
        );
    }

    @Test
    void shouldRejectBothSearchCriteria() {

        assertThrows(
                ResponseStatusException.class,
                () -> service.searchPolicies(
                        "POL-1", "Alex", null, 0, 10
                )
        );
    }

    @Test
    void shouldRejectDateOfBirthWithoutPolicyIdentifier() {

        assertThrows(
                ResponseStatusException.class,
                () -> service.searchPolicies(
                        null,
                        "Alex",
                        LocalDate.of(1990, 1, 1),
                        0,
                        10
                )
        );
    }

    @Test
    void shouldRejectMissingSearchCriteria() {

        assertThrows(
                ResponseStatusException.class,
                () -> service.searchPolicies(
                        " ", null, null, 0, 10
                )
        );
    }
}
