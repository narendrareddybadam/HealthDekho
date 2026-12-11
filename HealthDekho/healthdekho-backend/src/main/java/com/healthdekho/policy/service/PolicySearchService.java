
package com.healthdekho.policy.service;

import com.healthdekho.persistence.entity.Customer;
import com.healthdekho.persistence.entity.CustomerPolicy;
import com.healthdekho.persistence.entity.PremiumInstallment;
import com.healthdekho.persistence.repository.customer.CustomerRepository;
import com.healthdekho.persistence.repository.policy.CustomerPolicyRepository;
import com.healthdekho.policy.dto.PolicySearchResponse;
import com.healthdekho.persistence.repository.payment.PremiumInstallmentRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PolicySearchService {

    private final CustomerRepository customerRepository;
    private final CustomerPolicyRepository customerPolicyRepository;
    private final PremiumInstallmentRepository installmentRepository;

    public PolicySearchService(
            CustomerRepository customerRepository,
            CustomerPolicyRepository customerPolicyRepository,
            PremiumInstallmentRepository installmentRepository) {

        this.customerRepository = customerRepository;
        this.customerPolicyRepository = customerPolicyRepository;
        this.installmentRepository = installmentRepository;
    }

    @Transactional(readOnly = true)
    public PolicySearchResponse searchPolicy(
            String customerEmail,
            String policyIdentifier) {

        // 1. Retrieve the authenticated customer.
        Customer customer = customerRepository
                .findByEmailIgnoreCase(customerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found"
                ));

        // 2. Retrieve the policy belonging to that customer.
        CustomerPolicy policy = customerPolicyRepository
                .findByPolicyNumberIgnoreCaseAndCustomer_CustomerId(
                        policyIdentifier.trim(),
                        customer.getCustomerId()
                )
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Policy not found"
                ));

        // 3. Retrieve all installments for this policy.
        List<PremiumInstallment> installments =
                installmentRepository
                        .findByCustomerPolicy_PolicyIdOrderByInstallmentNumberAsc(
                                policy.getPolicyId()
                        );

        // 4. Calculate total premium paid.
        BigDecimal totalPremiumPaid = installments.stream()
                .map(PremiumInstallment::getPaidAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 5. Calculate remaining premium.
        BigDecimal totalRemainingPremiumAmount =
                policy.getTotalPremiumPayable()
                        .subtract(totalPremiumPaid);

        // 6. Return the policy search response.
        return new PolicySearchResponse(
                policy.getPolicyNumber(),
                customer.getFullName(),
                policy.getInsuranceProduct().getPolicyName(),
                policy.getInsuranceProduct().getTermMonths(),
                policy.getStartDate(),
                policy.getMaturityDate(),
                policy.getTotalPremiumPayable(),
                totalPremiumPaid,
                totalRemainingPremiumAmount
        );
    }
}
