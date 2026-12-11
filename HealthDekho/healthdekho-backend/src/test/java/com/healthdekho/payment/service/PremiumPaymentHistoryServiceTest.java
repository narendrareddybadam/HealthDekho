package com.healthdekho.payment.service;

import com.healthdekho.persistence.entity.*;
import com.healthdekho.persistence.repository.customer.CustomerRepository;
import com.healthdekho.persistence.repository.policy.CustomerPolicyRepository;
import com.healthdekho.persistence.repository.payment.PremiumPaymentRepository;
import org.junit.jupiter.api.BeforeEach;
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
class PremiumPaymentHistoryServiceTest {
    @Mock private CustomerRepository customers;
    @Mock private CustomerPolicyRepository policies;
    @Mock private PremiumPaymentRepository payments;
    @InjectMocks private PremiumPaymentHistoryService service;
    private Customer customer; private CustomerPolicy policy;
    @BeforeEach void setup(){ customer=mock(Customer.class); policy=mock(CustomerPolicy.class); }
    private void stubOwnership(){
        when(customers.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.of(customer));
        when(customer.getCustomerId()).thenReturn(7L);
        when(policies.findByPolicyNumberIgnoreCaseAndCustomer_CustomerId("POL-1",7L)).thenReturn(Optional.of(policy));
        when(policy.getPolicyId()).thenReturn(11L);
    }
    @Test void shouldReturnPaymentHistoryForValidCustomerAndPolicy(){
        stubOwnership(); PremiumInstallment installment=mock(PremiumInstallment.class);
        when(installment.getInstallmentNumber()).thenReturn(2);
        PremiumPayment payment=new PremiumPayment(installment,"TX-1",LocalDate.now(),new BigDecimal("500.00"),new BigDecimal("0.00"),"UPI");
        when(payments.findByPremiumInstallment_CustomerPolicy_PolicyIdOrderByPaymentDateDesc(11L)).thenReturn(List.of(payment));
        var result=service.getPaymentHistory("user@example.com","POL-1");
        assertEquals(1,result.size()); assertEquals(2,result.get(0).installmentNumber());
        assertEquals("TX-1",result.get(0).transactionReference()); assertNull(result.get(0).paymentId());
    }
    @Test void shouldReturnEmptyHistoryWhenNoPaymentsExist(){
        stubOwnership(); when(payments.findByPremiumInstallment_CustomerPolicy_PolicyIdOrderByPaymentDateDesc(11L)).thenReturn(List.of());
        assertTrue(service.getPaymentHistory("user@example.com","POL-1").isEmpty());
    }
    @Test void shouldRejectUnknownCustomer(){
        when(customers.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class,()->service.getPaymentHistory("user@example.com","POL-1"));
        verifyNoInteractions(policies,payments);
    }
    @Test void shouldRejectPolicyNotOwnedByCustomer(){
        when(customers.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.of(customer));
        when(customer.getCustomerId()).thenReturn(7L);
        when(policies.findByPolicyNumberIgnoreCaseAndCustomer_CustomerId("POL-1",7L)).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class,()->service.getPaymentHistory("user@example.com","POL-1"));
        verifyNoInteractions(payments);
    }
}
