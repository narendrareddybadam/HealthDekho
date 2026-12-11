package com.healthdekho.payment.service;

import com.healthdekho.persistence.entity.*;
import com.healthdekho.persistence.repository.customer.CustomerRepository;
import com.healthdekho.persistence.repository.policy.CustomerPolicyRepository;
import com.healthdekho.persistence.repository.payment.PremiumInstallmentRepository;
import com.healthdekho.payment.dto.PremiumInstallmentResponse;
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
class PremiumPaymentScheduleServiceTest {
    private CustomerRepository customerRepository;
    private CustomerPolicyRepository policyRepository;
    private PremiumInstallmentRepository installmentRepository;
    private PremiumPaymentScheduleService service;
    private Customer customer;
    private CustomerPolicy policy;

    @BeforeEach
    void setUp() {
        customerRepository = mock(CustomerRepository.class);
        policyRepository = mock(CustomerPolicyRepository.class);
        installmentRepository = mock(PremiumInstallmentRepository.class);
        service = new PremiumPaymentScheduleService(customerRepository, policyRepository, installmentRepository);
        customer = mock(Customer.class);
        policy = mock(CustomerPolicy.class);
        when(customerRepository.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.of(customer));
        when(customer.getCustomerId()).thenReturn(7L);
        when(policyRepository.findByPolicyNumberIgnoreCaseAndCustomer_CustomerId("HDP-2026-0001", 7L))
                .thenReturn(Optional.of(policy));
        when(policy.getPolicyId()).thenReturn(9L);
    }

    @Test
    void shouldReturnMappedInstallmentSchedule() {
        PremiumInstallment installment = mock(PremiumInstallment.class);
        when(installment.getInstallmentId()).thenReturn(11L);
        when(installment.getInstallmentNumber()).thenReturn(1);
        when(installment.getScheduledAmount()).thenReturn(new BigDecimal("1000.00"));
        when(installment.getPaidAmount()).thenReturn(new BigDecimal("250.00"));
        when(installment.getDueDate()).thenReturn(LocalDate.now().plusDays(5));
        when(installment.getGracePeriodEndDate()).thenReturn(LocalDate.now().plusMonths(1));
        when(installmentRepository.findByCustomerPolicy_PolicyIdOrderByInstallmentNumberAsc(9L))
                .thenReturn(List.of(installment));

        List<PremiumInstallmentResponse> result =
                service.getPaymentSchedule("user@example.com", "HDP-2026-0001");

        assertEquals(1, result.size());
        assertEquals("PARTIALLY_PAID", result.get(0).paymentStatus());
        assertEquals(0, new BigDecimal("750.00").compareTo(result.get(0).remainingAmount()));
        assertTrue(result.get(0).paymentEligible());
    }

    @Test
    void shouldReturnEmptyScheduleWhenPolicyHasNoInstallments() {
        when(installmentRepository.findByCustomerPolicy_PolicyIdOrderByInstallmentNumberAsc(9L))
                .thenReturn(List.of());
        assertTrue(service.getPaymentSchedule("user@example.com", "HDP-2026-0001").isEmpty());
    }

    @Test
    void shouldRejectUnknownCustomer() {
        when(customerRepository.findByEmailIgnoreCase("missing@example.com")).thenReturn(Optional.empty());
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.getPaymentSchedule("missing@example.com", "HDP-2026-0001"));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void shouldRejectPolicyNotOwnedByCustomer() {
        when(policyRepository.findByPolicyNumberIgnoreCaseAndCustomer_CustomerId("HDP-2026-0001", 7L))
                .thenReturn(Optional.empty());
        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> service.getPaymentSchedule("user@example.com", "HDP-2026-0001"));
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }
}
