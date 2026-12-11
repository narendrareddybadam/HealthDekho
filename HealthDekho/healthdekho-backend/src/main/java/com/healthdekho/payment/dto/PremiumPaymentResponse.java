
package com.healthdekho.payment.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PremiumPaymentResponse(

        Long paymentId,

        Long installmentId,

        Integer installmentNumber,

        String transactionReference,

        LocalDate paymentDate,

        BigDecimal amountPaid,

        BigDecimal penaltyAmount,

        BigDecimal totalAmountCollected,

        BigDecimal installmentPaidAmount,

        BigDecimal installmentRemainingAmount,

        String paymentStatus

) {
}
