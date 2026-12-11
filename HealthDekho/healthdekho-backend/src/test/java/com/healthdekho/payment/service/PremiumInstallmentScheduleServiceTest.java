package com.healthdekho.payment.service;

import com.healthdekho.persistence.entity.PremiumInstallment;
import com.healthdekho.persistence.repository.payment.PremiumInstallmentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PremiumInstallmentScheduleServiceTest {
    @Mock private PremiumInstallmentRepository repository;
    @InjectMocks private PremiumInstallmentScheduleService service;
    private PremiumInstallment installment(int number, String scheduled, String paid, LocalDate graceEnd) {
        PremiumInstallment p=mock(PremiumInstallment.class);
        LocalDate due=LocalDate.now().minusMonths(1);
        when(p.getInstallmentId()).thenReturn((long)number);
        when(p.getInstallmentNumber()).thenReturn(number);
        when(p.getDueDate()).thenReturn(due);
        when(p.getGracePeriodEndDate()).thenReturn(graceEnd);
        when(p.getScheduledAmount()).thenReturn(new BigDecimal(scheduled));
        when(p.getPaidAmount()).thenReturn(new BigDecimal(paid));
        return p;
    }
    @Test void shouldReturnEmptySchedule() {
        when(repository.findByCustomerPolicy_PolicyIdOrderByInstallmentNumberAsc(10L)).thenReturn(List.of());
        assertTrue(service.getInstallmentSchedule(10L).isEmpty());
    }
    @Test void shouldMapPendingInstallment() {
        var p=installment(1,"1000.00","0.00",LocalDate.now().plusDays(5));
        when(repository.findByCustomerPolicy_PolicyIdOrderByInstallmentNumberAsc(10L)).thenReturn(List.of(p));
        var result=service.getInstallmentSchedule(10L).get(0);
        assertEquals("PENDING",result.paymentStatus()); assertTrue(result.paymentEligible());
        assertEquals(0,new BigDecimal("1000.00").compareTo(result.remainingAmount()));
    }
    @Test void shouldMapPartiallyPaidInstallment() {
        var p=installment(1,"1000.00","300.00",LocalDate.now().plusDays(5));
        when(repository.findByCustomerPolicy_PolicyIdOrderByInstallmentNumberAsc(10L)).thenReturn(List.of(p));
        var result=service.getInstallmentSchedule(10L).get(0);
        assertEquals("PARTIALLY_PAID",result.paymentStatus()); assertTrue(result.paymentEligible());
        assertEquals(0,new BigDecimal("700.00").compareTo(result.remainingAmount()));
    }
    @Test void shouldMapPaidInstallment() {
        var p=installment(1,"1000.00","1000.00",LocalDate.now().minusDays(5));
        when(repository.findByCustomerPolicy_PolicyIdOrderByInstallmentNumberAsc(10L)).thenReturn(List.of(p));
        var result=service.getInstallmentSchedule(10L).get(0);
        assertEquals("PAID",result.paymentStatus()); assertFalse(result.paymentEligible());
    }
    @Test void shouldMapOverdueInstallment() {
        var p=installment(1,"1000.00","0.00",LocalDate.now().minusDays(1));
        when(repository.findByCustomerPolicy_PolicyIdOrderByInstallmentNumberAsc(10L)).thenReturn(List.of(p));
        assertEquals("OVERDUE",service.getInstallmentSchedule(10L).get(0).paymentStatus());
    }
    @Test void shouldPreserveRepositoryOrder() {
        var first=installment(1,"1000.00","0.00",LocalDate.now().plusDays(5));
        var second=installment(2,"1000.00","0.00",LocalDate.now().plusDays(5));
        when(repository.findByCustomerPolicy_PolicyIdOrderByInstallmentNumberAsc(10L)).thenReturn(List.of(first,second));
        var result=service.getInstallmentSchedule(10L);
        assertEquals(1,result.get(0).installmentNumber()); assertEquals(2,result.get(1).installmentNumber());
    }
}
