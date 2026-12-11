
package com.healthdekho.customer.service;

import java.util.List;

import com.healthdekho.customer.dto.CustomerPolicyResponse;
import com.healthdekho.persistence.entity.Customer;
import com.healthdekho.persistence.entity.CustomerPolicy;
import com.healthdekho.persistence.repository.customer.CustomerRepository;
import com.healthdekho.persistence.repository.policy.CustomerPolicyRepository;

import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerDashboardService {

    private final CustomerRepository customerRepository;
    private final CustomerPolicyRepository customerPolicyRepository;

    public CustomerDashboardService(
            CustomerRepository customerRepository,
            CustomerPolicyRepository customerPolicyRepository) {

        this.customerRepository = customerRepository;
        this.customerPolicyRepository = customerPolicyRepository;
    }

    @Transactional(readOnly = true)
    public List<CustomerPolicyResponse> getCustomerPolicies(String email) {

        Customer customer = customerRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Authenticated customer was not found"
                        )
                );

        List<CustomerPolicy> policies =
                customerPolicyRepository.findByCustomer_CustomerId(
                        customer.getCustomerId()
                );

        return policies.stream()
                .map(this::convertToResponse)
                .toList();
    }

    private CustomerPolicyResponse convertToResponse(
            CustomerPolicy policy) {

        return new CustomerPolicyResponse(
                policy.getPolicyNumber(),
                policy.getInsuranceProduct().getPolicyName(),
                policy.getInsuranceProduct().getPolicyType(),
                policy.getInsuranceProduct().getTermMonths(),
                policy.getStartDate(),
                policy.getMaturityDate(),
                policy.getPremiumFrequency(),
                policy.getPremiumAmount(),
                policy.getSumInsured(),
                policy.getStatus()
        );
    }
}
