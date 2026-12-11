
package com.healthdekho.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalDate;

@Entity
@Table(
    name = "premium_payments",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "premium_payments_transaction_reference_key",
            columnNames = {"transaction_reference"}
        )
    }
)
public class PremiumPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "payment_id")
    private Long paymentId;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "installment_id", nullable = false)
    private PremiumInstallment premiumInstallment;

    @NotBlank
    @Column(name = "receipt_number", nullable = false, length = 50)
    private String receiptNumber;

    @Column(
        name = "transaction_reference",
        length = 100
    )
    private String transactionReference;

    @NotNull
    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate;

    // Premium portion paid, excluding penalty.
    @NotNull
    @DecimalMin("0.01")
    @Column(
        name = "premium_paid",
        nullable = false,
        precision = 15,
        scale = 2
    )
    private BigDecimal amountPaid;

    // Late penalty collected separately.
    @DecimalMin("0.00")
    @Column(
        name = "penalty_paid",
        precision = 15,
        scale = 2
    )
    private BigDecimal penaltyAmount;

    @Column(name = "payment_method", length = 30)
    private String paymentMethod;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    // Required by JPA.
    protected PremiumPayment() {
    }

    // Constructor used to create a payment-history transaction.
    public PremiumPayment(
            PremiumInstallment premiumInstallment,
            String transactionReference,
            LocalDate paymentDate,
            BigDecimal amountPaid,
            BigDecimal penaltyAmount,
            String paymentMethod) {

        if (premiumInstallment == null) {
            throw new IllegalArgumentException(
                "Premium installment is required"
            );
        }

        if (paymentDate == null) {
            throw new IllegalArgumentException(
                "Payment date is required"
            );
        }

        if (amountPaid == null
                || amountPaid.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Premium payment amount must be positive"
            );
        }

        if (penaltyAmount == null
                || penaltyAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                "Penalty amount cannot be negative"
            );
        }

        this.premiumInstallment = premiumInstallment;
        this.receiptNumber = createReceiptNumber();
        this.transactionReference = transactionReference;
        this.paymentDate = paymentDate;
        this.amountPaid = amountPaid;
        this.penaltyAmount = penaltyAmount;
        this.paymentMethod = paymentMethod;
        this.createdAt = LocalDateTime.now();
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    private String createReceiptNumber() {
        return "RCP-" + java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase(java.util.Locale.ROOT);
    }

    public Long getPaymentId() {
        return paymentId;
    }

    public String getReceiptNumber() {
        return receiptNumber;
    }

    public PremiumInstallment getPremiumInstallment() {
        return premiumInstallment;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public BigDecimal getPremiumPaid() {
        return amountPaid;
    }

    public BigDecimal getPenaltyAmount() {
        return penaltyAmount;
    }

    public BigDecimal getPenaltyPaid() {
        return penaltyAmount;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
