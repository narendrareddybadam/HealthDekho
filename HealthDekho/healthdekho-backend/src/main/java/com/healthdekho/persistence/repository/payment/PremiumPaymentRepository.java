
package com.healthdekho.persistence.repository.payment;

import com.healthdekho.persistence.entity.PremiumPayment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PremiumPaymentRepository
        extends JpaRepository<PremiumPayment, Long> {

    List<PremiumPayment>
    findByPremiumInstallment_InstallmentIdOrderByPaymentDateDesc(
            Long installmentId
    );

    List<PremiumPayment> findAllByTransactionReferenceIgnoreCase(
            String transactionReference
    );

    boolean existsByTransactionReferenceIgnoreCase(
            String transactionReference
    );

    // Retrieve all payment transactions associated with a policy.
    List<PremiumPayment>
    findByPremiumInstallment_CustomerPolicy_PolicyIdOrderByPaymentDateDesc(
            Long policyId
    );
}
