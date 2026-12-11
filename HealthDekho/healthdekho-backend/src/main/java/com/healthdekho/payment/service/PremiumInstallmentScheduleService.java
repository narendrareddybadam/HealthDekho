
package com.healthdekho.payment.service;

import com.healthdekho.payment.dto.PremiumInstallmentResponse;
import com.healthdekho.persistence.entity.PremiumInstallment;
import com.healthdekho.persistence.repository.payment.PremiumInstallmentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class PremiumInstallmentScheduleService {

    private static final BigDecimal OVERDUE_PENALTY_RATE =
            new BigDecimal("0.10");

    private static final BigDecimal ZERO =
            BigDecimal.ZERO.setScale(2);

    private final PremiumInstallmentRepository installmentRepository;

    public PremiumInstallmentScheduleService(
            PremiumInstallmentRepository installmentRepository) {
        this.installmentRepository = installmentRepository;
    }

    @Transactional(readOnly = true)
    public List<PremiumInstallmentResponse> getInstallmentSchedule(
            Long policyId) {

        List<PremiumInstallment> installments =
                installmentRepository
                        .findByCustomerPolicy_PolicyIdOrderByInstallmentNumberAsc(
                                policyId
                        );

        LocalDate today = LocalDate.now();

        return installments.stream()
                .map(installment -> mapToResponse(installment, today))
                .toList();
    }

    private PremiumInstallmentResponse mapToResponse(
            PremiumInstallment installment,
            LocalDate today) {

        BigDecimal scheduledAmount = installment.getScheduledAmount();
        BigDecimal paidAmount = installment.getPaidAmount();

        BigDecimal remainingAmount =
                scheduledAmount.subtract(paidAmount)
                        .max(BigDecimal.ZERO);

        String paymentStatus =
                determinePaymentStatus(
                        scheduledAmount,
                        paidAmount,
                        installment.getGracePeriodEndDate(),
                        today
                );

        boolean paymentEligible =
                remainingAmount.compareTo(BigDecimal.ZERO) > 0;

        // Calculate penalty only if it has not already been charged.
        BigDecimal existingPenalty =
                installment.getPenaltyAmount() == null
                        ? ZERO
                        : installment.getPenaltyAmount();

        BigDecimal overduePenalty = ZERO;

        if ("OVERDUE".equals(paymentStatus)
                && paymentEligible
                && existingPenalty.compareTo(BigDecimal.ZERO) == 0) {

            overduePenalty = remainingAmount
                    .multiply(OVERDUE_PENALTY_RATE)
                    .setScale(2, RoundingMode.HALF_UP);
        }

        // Remaining premium plus any new applicable penalty.
        BigDecimal totalPayable =
                remainingAmount.add(overduePenalty)
                        .setScale(2, RoundingMode.HALF_UP);

        return new PremiumInstallmentResponse(
                installment.getInstallmentId(),
                installment.getInstallmentNumber(),
                YearMonth.from(installment.getDueDate()),
                scheduledAmount,
                installment.getDueDate(),
                installment.getGracePeriodEndDate(),
                paymentStatus,
                paidAmount,
                remainingAmount,
                paymentEligible,
                overduePenalty,
                totalPayable
        );
    }

    private String determinePaymentStatus(
            BigDecimal scheduledAmount,
            BigDecimal paidAmount,
            LocalDate gracePeriodEndDate,
            LocalDate today) {

        if (paidAmount.compareTo(scheduledAmount) >= 0) {
            return "PAID";
        }

        if (today.isAfter(gracePeriodEndDate)) {
            return "OVERDUE";
        }

        if (paidAmount.compareTo(BigDecimal.ZERO) > 0) {
            return "PARTIALLY_PAID";
        }

        return "PENDING";
    }
}
