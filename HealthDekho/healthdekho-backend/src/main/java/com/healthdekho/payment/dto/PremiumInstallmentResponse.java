package com.healthdekho.payment.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;

public record PremiumInstallmentResponse(

        Long installmentId,
        Integer installmentNumber,
        YearMonth paymentPeriod,
        BigDecimal premiumAmount,
        LocalDate dueDate,
        LocalDate gracePeriodEndDate,
        String paymentStatus,
        BigDecimal paidAmount,
        BigDecimal remainingAmount,
        boolean paymentEligible,
        BigDecimal overduePenalty,
        BigDecimal totalPayable

) {
}