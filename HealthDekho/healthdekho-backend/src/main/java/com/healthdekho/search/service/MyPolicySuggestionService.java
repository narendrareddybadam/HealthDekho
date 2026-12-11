
package com.healthdekho.search.service;

import com.healthdekho.persistence.entity.Customer;
import com.healthdekho.persistence.entity.CustomerPolicy;
import com.healthdekho.persistence.repository.customer.CustomerRepository;
import com.healthdekho.persistence.repository.policy.CustomerPolicyRepository;
import com.healthdekho.search.dto.MyPolicySuggestionResponse;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class MyPolicySuggestionService {

    private final CustomerRepository customerRepository;
    private final CustomerPolicyRepository customerPolicyRepository;

    public MyPolicySuggestionService(
            CustomerRepository customerRepository,
            CustomerPolicyRepository customerPolicyRepository) {

        this.customerRepository = customerRepository;
        this.customerPolicyRepository = customerPolicyRepository;
    }

    public List<MyPolicySuggestionResponse> getMyPolicies(
            String customerEmail) {

        Customer customer = customerRepository
                .findByEmailIgnoreCase(customerEmail)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer not found"
                ));

        List<CustomerPolicy> policies =
                customerPolicyRepository.findByCustomer_CustomerId(
                        customer.getCustomerId()
                );

        return policies.stream()
                .sorted(Comparator.comparing(
                        CustomerPolicy::getPolicyNumber
                ))
                .map(policy -> new MyPolicySuggestionResponse(
                        policy.getPolicyNumber(),
                        policy.getInsuranceProduct().getPolicyName(),
                        policy.getInsuranceProduct().getPolicyType()
                ))
                .toList();
    }
}
