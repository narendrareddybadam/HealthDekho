package com.healthdekho.policy.service;

import com.healthdekho.persistence.entity.*;
import com.healthdekho.persistence.repository.customer.CustomerRepository;
import com.healthdekho.persistence.repository.policy.CustomerPolicyRepository;
import com.healthdekho.persistence.repository.payment.PremiumInstallmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PolicySearchServiceTest {
    @Mock private CustomerRepository customers;
    @Mock private CustomerPolicyRepository policies;
    @Mock private PremiumInstallmentRepository installments;
    @InjectMocks private PolicySearchService service;
    @Test void shouldReturnPolicyAndPremiumSummary() {
        Customer customer=mock(Customer.class); when(customer.getCustomerId()).thenReturn(4L); when(customer.getFullName()).thenReturn("Alex Kumar");
        when(customers.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.of(customer));
        InsuranceProduct product=mock(InsuranceProduct.class); when(product.getPolicyName()).thenReturn("Health Secure"); when(product.getTermMonths()).thenReturn(120);
        CustomerPolicy policy=mock(CustomerPolicy.class); when(policy.getPolicyNumber()).thenReturn("POL-1"); when(policy.getInsuranceProduct()).thenReturn(product);
        when(policy.getPolicyId()).thenReturn(8L); when(policy.getStartDate()).thenReturn(LocalDate.of(2025,1,1)); when(policy.getMaturityDate()).thenReturn(LocalDate.of(2035,1,1));
        when(policy.getTotalPremiumPayable()).thenReturn(new BigDecimal("10000.00"));
        when(policies.findByPolicyNumberIgnoreCaseAndCustomer_CustomerId("POL-1",4L)).thenReturn(Optional.of(policy));
        PremiumInstallment installment=mock(PremiumInstallment.class); when(installment.getPaidAmount()).thenReturn(new BigDecimal("2500.00"));
        when(installments.findByCustomerPolicy_PolicyIdOrderByInstallmentNumberAsc(8L)).thenReturn(List.of(installment));
        var result=service.searchPolicy("user@example.com"," POL-1 ");
        assertEquals("POL-1",result.policyIdentifier()); assertEquals("Alex Kumar",result.customerName());
        assertEquals(0,new BigDecimal("2500.00").compareTo(result.totalPremiumPaid()));
        assertEquals(0,new BigDecimal("7500.00").compareTo(result.totalRemainingPremiumAmount()));
    }
    @Test void shouldRejectUnknownCustomer() {
        when(customers.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class,()->service.searchPolicy("user@example.com","POL-1"));
        verifyNoInteractions(policies,installments);
    }
    @Test void shouldRejectPolicyNotOwnedByCustomer() {
        Customer customer=mock(Customer.class); when(customer.getCustomerId()).thenReturn(4L);
        when(customers.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.of(customer));
        when(policies.findByPolicyNumberIgnoreCaseAndCustomer_CustomerId("POL-1",4L)).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class,()->service.searchPolicy("user@example.com","POL-1"));
        verifyNoInteractions(installments);
    }
}
