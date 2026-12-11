
package com.healthdekho.payment.service;

import com.healthdekho.payment.dto.PremiumPaymentRequest;
import com.healthdekho.payment.dto.PremiumPaymentResponse;
import com.healthdekho.persistence.entity.Customer;
import com.healthdekho.persistence.entity.CustomerPolicy;
import com.healthdekho.persistence.entity.PremiumInstallment;
import com.healthdekho.persistence.entity.PremiumPayment;
import com.healthdekho.persistence.repository.customer.CustomerRepository;
import com.healthdekho.persistence.repository.payment.PremiumInstallmentRepository;
import com.healthdekho.persistence.repository.payment.PremiumPaymentRepository;
import com.healthdekho.persistence.repository.policy.CustomerPolicyRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class PremiumPaymentProcessingService {

    private static final BigDecimal PENALTY_RATE =
            new BigDecimal("0.10");

    private static final BigDecimal ZERO =
            BigDecimal.ZERO.setScale(2);

    private static final ZoneId PAYMENT_ZONE =
            ZoneId.of("Asia/Kolkata");

    private final CustomerRepository customerRepository;
    private final CustomerPolicyRepository customerPolicyRepository;
    private final PremiumInstallmentRepository installmentRepository;
    private final PremiumPaymentRepository paymentRepository;

    @PersistenceContext
    private EntityManager entityManager;

    public PremiumPaymentProcessingService(
            CustomerRepository customerRepository,
            CustomerPolicyRepository customerPolicyRepository,
            PremiumInstallmentRepository installmentRepository,
            PremiumPaymentRepository paymentRepository) {

        this.customerRepository = customerRepository;
        this.customerPolicyRepository = customerPolicyRepository;
        this.installmentRepository = installmentRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public List<PremiumPaymentResponse> processPayment(
            String customerEmail,
            String policyNumber,
            PremiumPaymentRequest request) {

        // The trainer RDS schema has one globally unique transaction_reference
        // per premium_payments row and no payment-batch table. Therefore one
        // request/reference can settle only one installment.
        List<Long> selectedIds = request.installmentIds();
        if (selectedIds.size() != 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Select exactly one installment per payment transaction. " +
                            "Use a separate transaction reference for each installment."
            );
        }

        // 1. Validate selected installment IDs.
        Set<Long> uniqueIds = new HashSet<>(selectedIds);

        if (uniqueIds.size() != selectedIds.size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Duplicate installment IDs are not allowed"
            );
        }

        // 2. Normalize the transaction reference.
        String transactionReference =
                request.transactionReference()
                        .trim()
                        .toUpperCase(Locale.ROOT);

        // 3. Acquire a PostgreSQL transaction-scoped lock.
        entityManager.createNativeQuery("""
                SELECT pg_advisory_xact_lock(
                    hashtext(:transactionReference)
                )
                """)
                .setParameter(
                        "transactionReference",
                        transactionReference
                )
                .getSingleResult();

        // 4. Prevent reuse of an existing transaction reference.
        if (paymentRepository.existsByTransactionReferenceIgnoreCase(
                transactionReference)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Transaction reference has already been used"
            );
        }

        // 5. Find the authenticated customer.
        Customer customer = customerRepository
                .findByEmailIgnoreCase(customerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found"
                ));

        // 6. Verify policy ownership.
        CustomerPolicy policy = customerPolicyRepository
                .findByPolicyNumberIgnoreCaseAndCustomer_CustomerId(
                        policyNumber,
                        customer.getCustomerId()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Policy not found"
                ));

        // 7. Lock selected installments in oldest-first order.
        List<PremiumInstallment> installments =
                installmentRepository.findSelectedInstallmentsForUpdate(
                        selectedIds,
                        policy.getPolicyId()
                );

        if (installments.size() != uniqueIds.size()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "One or more selected installments are invalid"
            );
        }

        // 8. Calculate total outstanding premium.
        BigDecimal totalOutstanding = installments.stream()
                .map(installment ->
                        installment.getScheduledAmount()
                                .subtract(installment.getPaidAmount()))
                .reduce(ZERO, BigDecimal::add);

        BigDecimal requestedAmount = request.amountPaid();

        if (requestedAmount.compareTo(totalOutstanding) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment exceeds the selected installments' outstanding amount"
            );
        }

        // 9. Capture payment date using India time.
        LocalDate paymentDate =
                LocalDate.now(PAYMENT_ZONE);

        BigDecimal remainingPayment = requestedAmount;

        List<PremiumPayment> paymentsToSave =
                new ArrayList<>();

        // 10. Allocate premium oldest-first.
        for (PremiumInstallment installment : installments) {

            if (remainingPayment.compareTo(ZERO) <= 0) {
                break;
            }

            BigDecimal outstanding =
                    installment.getScheduledAmount()
                            .subtract(installment.getPaidAmount());

            if (outstanding.compareTo(ZERO) <= 0) {
                continue;
            }

            BigDecimal allocatedAmount =
                    remainingPayment.min(outstanding);

            // 11. Calculate one-time late penalty.
            BigDecimal penaltyAmount = ZERO;

            if (paymentDate.isAfter(
                    installment.getGracePeriodEndDate())) {

                List<PremiumPayment> previousPayments =
                        paymentRepository
                                .findByPremiumInstallment_InstallmentIdOrderByPaymentDateDesc(
                                        installment.getInstallmentId()
                                );

                boolean penaltyAlreadyCharged =
                        previousPayments.stream()
                                .anyMatch(payment ->
                                        payment.getPenaltyAmount()
                                                .compareTo(ZERO) > 0
                                );

                if (!penaltyAlreadyCharged) {
                    penaltyAmount = outstanding
                            .multiply(PENALTY_RATE)
                            .setScale(2, RoundingMode.HALF_UP);
                }
            }

            // 13. Persist trainer-schema accounting: amount_paid includes
            // premium plus penalty; penalty_amount stores the penalty portion.
            installment.applyPayment(allocatedAmount, penaltyAmount);

            // 14. Create payment-history record.
            PremiumPayment payment = new PremiumPayment(
                    installment,
                    transactionReference,
                    paymentDate,
                    allocatedAmount,
                    penaltyAmount,
                    request.paymentMethod().trim()
            );

            paymentsToSave.add(payment);

            remainingPayment =
                    remainingPayment.subtract(allocatedAmount);
        }

        // 15. Save all payment records.
        List<PremiumPayment> savedPayments =
                paymentRepository.saveAllAndFlush(paymentsToSave);

        // 16. Build payment response. Policy status remains within the
        // trainer schema's allowed values; completion is derived from installments.
        return savedPayments.stream()
                .map(this::mapToResponse)
                .toList();
    }

    private PremiumPaymentResponse mapToResponse(
            PremiumPayment payment) {

        PremiumInstallment installment =
                payment.getPremiumInstallment();

        BigDecimal premiumPaid =
                payment.getAmountPaid();

        BigDecimal penalty =
                payment.getPenaltyAmount();

        BigDecimal remaining =
                installment.getScheduledAmount()
                        .subtract(installment.getPaidAmount());

        BigDecimal totalCollected =
                premiumPaid.add(penalty);

        String paymentStatus =
                calculatePaymentStatus(
                        installment,
                        payment.getPaymentDate()
                );

        return new PremiumPaymentResponse(
                payment.getPaymentId(),
                installment.getInstallmentId(),
                installment.getInstallmentNumber(),
                payment.getTransactionReference(),
                payment.getPaymentDate(),
                premiumPaid,
                penalty,
                totalCollected,
                installment.getPaidAmount(),
                remaining,
                paymentStatus
        );
    }

    // 18. Calculate payment status consistently with the schedule API.
    private String calculatePaymentStatus(
            PremiumInstallment installment,
            LocalDate paymentDate) {

        BigDecimal scheduledAmount =
                installment.getScheduledAmount();

        BigDecimal paidAmount =
                installment.getPaidAmount();

        InstallmentStatus status;

        if (paidAmount.compareTo(scheduledAmount) >= 0) {
            status = InstallmentStatus.PAID;

        } else if (paymentDate.isAfter(
                installment.getGracePeriodEndDate())) {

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
