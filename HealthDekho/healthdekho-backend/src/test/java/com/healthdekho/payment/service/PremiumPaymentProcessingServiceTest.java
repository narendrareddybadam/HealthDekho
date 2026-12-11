package com.healthdekho.payment.service;

import com.healthdekho.payment.dto.PremiumPaymentRequest;
import com.healthdekho.persistence.entity.*;
import com.healthdekho.persistence.repository.customer.CustomerRepository;
import com.healthdekho.persistence.repository.policy.CustomerPolicyRepository;
import com.healthdekho.persistence.repository.payment.PremiumInstallmentRepository;
import com.healthdekho.persistence.repository.payment.PremiumPaymentRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PremiumPaymentProcessingServiceTest {
    @Mock private CustomerRepository customers;
    @Mock private CustomerPolicyRepository policies;
    @Mock private PremiumInstallmentRepository installments;
    @Mock private PremiumPaymentRepository payments;
    @Mock private EntityManager entityManager;
    @Mock private Query query;
    @InjectMocks private PremiumPaymentProcessingService service;
    private Customer customer; private CustomerPolicy policy;

    @BeforeEach void setup(){
        ReflectionTestUtils.setField(service,"entityManager",entityManager);
        customer=mock(Customer.class); policy=mock(CustomerPolicy.class);
    }
    private void stubLock() {
        when(entityManager.createNativeQuery(anyString())).thenReturn(query);
        when(query.setParameter(eq("transactionReference"),anyString())).thenReturn(query);
        when(query.getSingleResult()).thenReturn(1);
    }
    private PremiumInstallment installment(long id,int number,String scheduled,String paid){
        PremiumInstallment p=spy(new PremiumInstallment(policy,number,LocalDate.now().minusDays(5),LocalDate.now().plusDays(5),new BigDecimal(scheduled)));
        ReflectionTestUtils.setField(p,"installmentId",id);
        if(new BigDecimal(paid).compareTo(BigDecimal.ZERO)>0) p.applyPayment(new BigDecimal(paid));
        return p;
    }
    private void stubOwner(){
        stubLock();
        when(payments.existsByTransactionReferenceIgnoreCase("TX-100")).thenReturn(false);
        when(customers.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.of(customer));
        when(customer.getCustomerId()).thenReturn(7L);
        when(policies.findByPolicyNumberIgnoreCaseAndCustomer_CustomerId("POL-1",7L)).thenReturn(Optional.of(policy));
        when(policy.getPolicyId()).thenReturn(11L);
    }
    private PremiumPaymentRequest request(List<Long> ids,String amount,String reference){
        return new PremiumPaymentRequest(ids,new BigDecimal(amount),reference,"UPI");
    }
    @Test void shouldRejectMultipleInstallmentsForOneUniqueTransactionReference(){
        assertThrows(ResponseStatusException.class,()->service.processPayment("user@example.com","POL-1",request(List.of(1L,2L),"100.00","TX-100")));
        verifyNoInteractions(payments,customers,policies,installments,entityManager);
    }

    @Test void shouldRejectDuplicateInstallmentIds(){
        assertThrows(ResponseStatusException.class,()->service.processPayment("user@example.com","POL-1",request(List.of(1L,1L),"100.00","TX-100")));
        verifyNoInteractions(payments,customers,policies,installments,entityManager);
    }
    @Test void shouldRejectPreviouslyUsedTransactionReference(){
        stubLock();
        when(payments.existsByTransactionReferenceIgnoreCase("TX-100")).thenReturn(true);
        assertThrows(ResponseStatusException.class,()->service.processPayment("user@example.com","POL-1",request(List.of(1L),"100.00"," tx-100 ")));
        verifyNoInteractions(customers,policies,installments);
    }
    @Test void shouldRejectUnknownCustomer(){
        stubLock();
        when(payments.existsByTransactionReferenceIgnoreCase("TX-100")).thenReturn(false);
        when(customers.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class,()->service.processPayment("user@example.com","POL-1",request(List.of(1L),"100.00","TX-100")));
        verifyNoInteractions(policies,installments);
    }
    @Test void shouldRejectInvalidSelectedInstallment(){
        stubOwner(); when(installments.findSelectedInstallmentsForUpdate(List.of(1L),11L)).thenReturn(List.of());
        assertThrows(ResponseStatusException.class,()->service.processPayment("user@example.com","POL-1",request(List.of(1L),"100.00","TX-100")));
        verify(payments,never()).saveAllAndFlush(anyList());
    }
    @Test void shouldRejectOverpayment(){
        stubOwner(); PremiumInstallment p=installment(1,1,"1000.00","0.00");
        when(installments.findSelectedInstallmentsForUpdate(List.of(1L),11L)).thenReturn(List.of(p));
        assertThrows(ResponseStatusException.class,()->service.processPayment("user@example.com","POL-1",request(List.of(1L),"1000.01","TX-100")));
        verify(payments,never()).saveAllAndFlush(anyList());
    }
    @Test void shouldProcessFullPaymentAndMarkPolicyFullyPaid(){
        stubOwner(); PremiumInstallment p=installment(1,1,"1000.00","0.00");
        when(installments.findSelectedInstallmentsForUpdate(List.of(1L),11L)).thenReturn(List.of(p));
        when(payments.saveAllAndFlush(anyList())).thenAnswer(invocation->invocation.getArgument(0));
        var result=service.processPayment("user@example.com","POL-1",request(List.of(1L),"1000.00"," tx-100 "));
        assertEquals(1,result.size()); assertEquals("TX-100",result.get(0).transactionReference());
        assertEquals("PAID",result.get(0).paymentStatus());
        assertEquals(0,new BigDecimal("1000.00").compareTo(p.getPaidAmount()));
        verify(policy,never()).markFullyPaid();
    }
    @Test void shouldAllocatePaymentAndKeepPolicyActiveWhenOtherInstallmentOutstanding(){
        stubOwner(); PremiumInstallment first=installment(1,1,"1000.00","0.00");
        PremiumInstallment second=installment(2,2,"1000.00","0.00");
        when(installments.findSelectedInstallmentsForUpdate(List.of(1L),11L)).thenReturn(List.of(first));
        when(payments.saveAllAndFlush(anyList())).thenAnswer(invocation->invocation.getArgument(0));
        var result=service.processPayment("user@example.com","POL-1",request(List.of(1L),"400.00","TX-100"));
        assertEquals(1,result.size()); assertEquals("PARTIALLY_PAID",result.get(0).paymentStatus());
        assertEquals(0,new BigDecimal("400.00").compareTo(first.getPaidAmount()));
        verify(policy,never()).markFullyPaid();
    }
}
