
package com.healthdekho.persistence.repository.payment;

import com.healthdekho.persistence.entity.PremiumInstallment;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface PremiumInstallmentRepository
        extends JpaRepository<PremiumInstallment, Long> {

    // Existing FR-4 method
    List<PremiumInstallment>
    findByCustomerPolicy_PolicyIdOrderByInstallmentNumberAsc(
            Long policyId
    );

    // Existing FR-4 method: lock selected installments during payment
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT installment
            FROM PremiumInstallment installment
            WHERE installment.installmentId IN :installmentIds
              AND installment.customerPolicy.policyId = :policyId
            ORDER BY installment.installmentNumber ASC
            """)
    List<PremiumInstallment> findSelectedInstallmentsForUpdate(
            @Param("installmentIds") List<Long> installmentIds,
            @Param("policyId") Long policyId
    );

    // FR-5: Fetch installments for multiple policies in one query
    @Query("""
            SELECT installment
            FROM PremiumInstallment installment
            WHERE installment.customerPolicy.policyId IN :policyIds
            """)
    List<PremiumInstallment> findAllForPolicies(
            @Param("policyIds") Collection<Long> policyIds
    );
}
