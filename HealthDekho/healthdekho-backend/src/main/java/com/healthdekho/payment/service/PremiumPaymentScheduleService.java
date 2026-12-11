
package com.healthdekho.payment.service;

import com.healthdekho.payment.dto.PremiumInstallmentResponse;
import com.healthdekho.persistence.entity.Customer;
import com.healthdekho.persistence.entity.CustomerPolicy;
import com.healthdekho.persistence.entity.PremiumInstallment;
import com.healthdekho.persistence.repository.customer.CustomerRepository;
import com.healthdekho.persistence.repository.policy.CustomerPolicyRepository;
import com.healthdekho.persistence.repository.payment.PremiumInstallmentRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Service
public class PremiumPaymentScheduleService {

    private static final BigDecimal OVERDUE_PENALTY_RATE =
            new BigDecimal("0.10");

    private static final BigDecimal ZERO =
            BigDecimal.ZERO.setScale(2);

    private final CustomerRepository customerRepository;
    private final CustomerPolicyRepository customerPolicyRepository;
    private final PremiumInstallmentRepository installmentRepository;

    public PremiumPaymentScheduleService(
            CustomerRepository customerRepository,
            CustomerPolicyRepository customerPolicyRepository,
            PremiumInstallmentRepository installmentRepository) {

        this.customerRepository = customerRepository;
        this.customerPolicyRepository = customerPolicyRepository;
        this.installmentRepository = installmentRepository;
    }

    @Transactional(readOnly = true)
    public List<PremiumInstallmentResponse> getPaymentSchedule(
            String customerEmail,
            String policyNumber) {

        // 1. Find the authenticated customer.
        Customer customer = customerRepository
                .findByEmailIgnoreCase(customerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found"
                ));

        // 2. Find the policy belonging to that customer.
        CustomerPolicy policy = customerPolicyRepository
                .findByPolicyNumberIgnoreCaseAndCustomer_CustomerId(
                        policyNumber,
                        customer.getCustomerId()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Policy not found"
                ));

        // 3. Retrieve installments in sequential order.
        List<PremiumInstallment> installments =
                installmentRepository
                        .findByCustomerPolicy_PolicyIdOrderByInstallmentNumberAsc(
                                policy.getPolicyId()
                        );

        // 4. Convert entities into response DTOs.
        LocalDate today = LocalDate.now();

        return installments.stream()
                .map(installment ->
                        mapToResponse(installment, today))
                .toList();
    }

    private PremiumInstallmentResponse mapToResponse(
            PremiumInstallment installment,
            LocalDate today) {

        BigDecimal scheduledAmount =
                installment.getScheduledAmount();

        BigDecimal paidAmount =
                installment.getPaidAmount();

        BigDecimal remainingAmount =
                scheduledAmount.subtract(paidAmount)
                        .max(BigDecimal.ZERO);

        String paymentStatus =
                calculatePaymentStatus(
                        scheduledAmount,
                        paidAmount,
                        installment.getGracePeriodEndDate(),
                        today
                );

        boolean paymentEligible =
                remainingAmount.compareTo(BigDecimal.ZERO) > 0;

        // Check whether a penalty has already been charged.
        BigDecimal existingPenalty =
                installment.getPenaltyAmount() == null
                        ? ZERO
                        : installment.getPenaltyAmount();

        // Calculate 10% penalty only when overdue
        // and no penalty has already been charged.
        BigDecimal overduePenalty = ZERO;

        if ("OVERDUE".equals(paymentStatus)
                && paymentEligible
                && existingPenalty.compareTo(BigDecimal.ZERO) == 0) {

            overduePenalty = remainingAmount
                    .multiply(OVERDUE_PENALTY_RATE)
                    .setScale(2, RoundingMode.HALF_UP);
        }

        // Calculate remaining premium plus applicable penalty.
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

    private String calculatePaymentStatus(
            BigDecimal scheduledAmount,
            BigDecimal paidAmount,
            LocalDate gracePeriodEndDate,
            LocalDate today) {

        InstallmentStatus status;

        if (paidAmount.compareTo(scheduledAmount) >= 0) {
            status = InstallmentStatus.PAID;

        } else if (today.isAfter(gracePeriodEndDate)) {
            status = InstallmentStatus.OVERDUE;

        } else if (paidAmount.compareTo(BigDecimal.ZERO) > 0) {
            status = InstallmentStatus.PARTIALLY_PAID;

        } else {
            status = InstallmentStatus.PENDING;
        }

        return switch (status) {
            case PAID -> "PAID";
            case OVERDUE -> "OVERDUE";
            case PARTIALLY_PAID -> "PARTIALLY_PAID";
            case PENDING -> "PENDING";
        };
    }

    private enum InstallmentStatus {
        PAID,
        OVERDUE,
        PARTIALLY_PAID,
        PENDING
    }
}
