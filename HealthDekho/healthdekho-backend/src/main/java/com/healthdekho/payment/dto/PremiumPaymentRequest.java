
package com.healthdekho.payment.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record PremiumPaymentRequest(

        @NotEmpty(message = "Select exactly one installment per payment transaction")
        @Size(max = 1, message = "Only one installment can be paid per transaction")
        List<
            @NotNull(message = "Installment ID cannot be null")
            @Positive(message = "Installment ID must be positive")
            Long
        > installmentIds,

        @NotNull(message = "Payment amount is required")
        @DecimalMin(
            value = "0.01",
            message = "Payment amount must be greater than zero"
        )
        BigDecimal amountPaid,

        @NotBlank(message = "Transaction reference is required")
        @Size(max = 100, message = "Transaction reference cannot exceed 100 characters")
        String transactionReference,

        @NotBlank(message = "Payment method is required")
        @Size(max = 30, message = "Payment method cannot exceed 30 characters")
        String paymentMethod

) {}
