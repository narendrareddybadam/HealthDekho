
package com.healthdekho.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(
    name = "premium_installments",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_installment_policy_number",
            columnNames = {"policy_id", "installment_number"}
        )
    }
)
public class PremiumInstallment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "installment_id")
    private Long installmentId;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "policy_id", nullable = false)
    private CustomerPolicy customerPolicy;

    @NotNull
    @Positive
    @Column(name = "installment_number", nullable = false)
    private Integer installmentNumber;

    @NotNull
    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @NotNull
    @Column(name = "grace_period_end_date", nullable = false)
    private LocalDate gracePeriodEndDate;

    @NotNull
    @DecimalMin("0.01")
    @Column(
        name = "premium_amount",
        nullable = false,
        precision = 15,
        scale = 2
    )
    private BigDecimal scheduledAmount;

    @DecimalMin("0.00")
    @Column(name = "penalty_amount", precision = 15, scale = 2)
    private BigDecimal penaltyAmount = BigDecimal.ZERO;

    @DecimalMin("0.00")
    @Column(
        name = "amount_paid",
        precision = 15,
        scale = 2
    )
    private BigDecimal paidAmount;

    @Column(name = "payment_status", length = 20)
    private String paymentStatus;

    // Required by JPA.
    protected PremiumInstallment() {
    }

    // Used when generating the installment schedule.
    public PremiumInstallment(
            CustomerPolicy customerPolicy,
            Integer installmentNumber,
            LocalDate dueDate,
            LocalDate gracePeriodEndDate,
            BigDecimal scheduledAmount) {

        if (customerPolicy == null) {
            throw new IllegalArgumentException(
                "Customer policy is required"
            );
        }

        if (installmentNumber == null || installmentNumber <= 0) {
            throw new IllegalArgumentException(
                "Installment number must be positive"
            );
        }

        if (dueDate == null) {
            throw new IllegalArgumentException(
                "Installment due date is required"
            );
        }

        if (gracePeriodEndDate == null
                || gracePeriodEndDate.isBefore(dueDate)) {
            throw new IllegalArgumentException(
                "Grace period end date cannot be before due date"
            );
        }

        if (scheduledAmount == null
                || scheduledAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Scheduled installment amount must be positive"
            );
        }

        this.customerPolicy = customerPolicy;
        this.installmentNumber = installmentNumber;
        this.dueDate = dueDate;
        this.gracePeriodEndDate = gracePeriodEndDate;
        this.scheduledAmount = scheduledAmount;
        this.paidAmount = BigDecimal.ZERO;
        this.paymentStatus = "PENDING";
    }

    /**
     * Applies a payment using the trainer schema's accounting convention:
     * amount_paid stores premium plus penalty, while penalty_amount stores
     * the cumulative penalty portion. Premium principal paid is amount_paid
     * minus penalty_amount.
     */
    public void applyPayment(
            BigDecimal premiumPayment,
            BigDecimal penaltyPayment) {

        if (premiumPayment == null
                || premiumPayment.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Premium payment amount must be positive");
        }
        if (penaltyPayment == null
                || penaltyPayment.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Penalty payment cannot be negative");
        }
        if (paidAmount == null || scheduledAmount == null) {
            throw new IllegalStateException("Installment payment information is incomplete");
        }

        BigDecimal outstandingPremium = scheduledAmount.subtract(getPaidAmount());
        if (premiumPayment.compareTo(outstandingPremium) > 0) {
            throw new IllegalArgumentException("Payment cannot exceed the outstanding premium amount");
        }

        paidAmount = paidAmount.add(premiumPayment).add(penaltyPayment);
        penaltyAmount = penaltyAmount.add(penaltyPayment);
        paymentStatus = getPaidAmount().compareTo(scheduledAmount) >= 0
                ? "PAID" : "PARTIALLY_PAID";
    }

    /** Applies a premium-only payment (no penalty). */
    public void applyPayment(BigDecimal premiumPayment) {
        applyPayment(premiumPayment, BigDecimal.ZERO);
    }

    /** Premium principal paid, excluding penalties. */
    public BigDecimal getPaidAmount() {
        BigDecimal totalCollected = paidAmount == null ? BigDecimal.ZERO : paidAmount;
        BigDecimal totalPenalty = penaltyAmount == null ? BigDecimal.ZERO : penaltyAmount;
        return totalCollected.subtract(totalPenalty);
    }

    /** Raw trainer-schema amount_paid value (premium plus penalty). */
    public BigDecimal getAmountPaid() {
        return paidAmount;
    }

    public Long getInstallmentId() {
        return installmentId;
    }

    public CustomerPolicy getCustomerPolicy() {
        return customerPolicy;
    }

    public Integer getInstallmentNumber() {
        return installmentNumber;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public LocalDate getGracePeriodEndDate() {
        return gracePeriodEndDate;
    }

    public BigDecimal getScheduledAmount() {
        return scheduledAmount;
    }

    public BigDecimal getPremiumAmount() {
        return scheduledAmount;
    }

    public BigDecimal getPenaltyAmount() {
        return penaltyAmount;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }
}
