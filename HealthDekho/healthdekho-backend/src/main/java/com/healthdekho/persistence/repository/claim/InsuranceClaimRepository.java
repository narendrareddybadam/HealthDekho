package com.healthdekho.persistence.repository.claim;

import com.healthdekho.persistence.entity.InsuranceClaim;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InsuranceClaimRepository extends JpaRepository<InsuranceClaim, Long> {

    Optional<InsuranceClaim> findByClaimNumber(String claimNumber);

    List<InsuranceClaim> findByCustomer_CustomerIdOrderByClaimDateDesc(Long customerId);

    List<InsuranceClaim> findByCustomerPolicy_PolicyIdOrderByClaimDateDesc(Long policyId);
}
