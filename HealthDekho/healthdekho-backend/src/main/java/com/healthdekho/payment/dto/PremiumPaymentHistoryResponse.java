
package com.healthdekho.payment.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PremiumPaymentHistoryResponse(

        Long paymentId,

        Integer installmentNumber,

        String transactionReference,

        LocalDate paymentDate,

        BigDecimal amountPaid,

        BigDecimal penaltyAmount,

        String paymentMethod

) {
}
