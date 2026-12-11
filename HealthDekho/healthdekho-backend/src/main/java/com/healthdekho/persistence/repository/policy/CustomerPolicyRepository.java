
package com.healthdekho.persistence.repository.policy;

import com.healthdekho.persistence.entity.CustomerPolicy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerPolicyRepository
        extends JpaRepository<CustomerPolicy, Long> {

    // Existing methods - FR-1 to FR-4
    List<CustomerPolicy> findByCustomer_CustomerId(Long customerId);

    Optional<CustomerPolicy> findByPolicyNumberIgnoreCase(String policyNumber);

    Optional<CustomerPolicy>
    findByPolicyNumberIgnoreCaseAndCustomer_CustomerId(
            String policyNumber,
            Long customerId
    );

    boolean existsByPolicyNumberIgnoreCase(String policyNumber);

    boolean existsByCustomer_CustomerIdAndInsuranceProduct_ProductId(
            Long customerId,
            Long productId
    );

    // FR-5: Search using policy identifier and customer DOB
    Optional<CustomerPolicy>
    findByPolicyNumberIgnoreCaseAndCustomer_DateOfBirth(
            String policyNumber,
            java.time.LocalDate dateOfBirth
    );

    // FR-5: Search policies using customer name with pagination
    @EntityGraph(attributePaths = {"customer", "insuranceProduct"})
    Page<CustomerPolicy> findByCustomer_FullNameContainingIgnoreCase(
            String customerName,
            Pageable pageable
    );
}
