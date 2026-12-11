
package com.healthdekho.recommendation.service;

import com.healthdekho.persistence.entity.CustomerPolicy;
import com.healthdekho.persistence.entity.InsuranceProduct;
import com.healthdekho.persistence.repository.policy.CustomerPolicyRepository;
import com.healthdekho.persistence.repository.product.InsuranceProductRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class EligibleProductService {

    private final InsuranceProductRepository insuranceProductRepository;
    private final CustomerPolicyRepository customerPolicyRepository;

    public EligibleProductService(
            InsuranceProductRepository insuranceProductRepository,
            CustomerPolicyRepository customerPolicyRepository) {

        this.insuranceProductRepository = insuranceProductRepository;
        this.customerPolicyRepository = customerPolicyRepository;
    }

    @Transactional(readOnly = true)
    public List<InsuranceProduct> findEligibleProducts(
            Long customerId,
            int customerAge) {

        // Step 1: Retrieve the customer's existing policies.
        List<CustomerPolicy> existingPolicies =
                customerPolicyRepository
                        .findByCustomer_CustomerId(customerId);

        // Step 2: Collect product IDs already registered by the customer.
        Set<Long> registeredProductIds = existingPolicies.stream()
                .map(policy -> policy.getInsuranceProduct().getProductId())
                .collect(Collectors.toSet());

        // Step 3: Retrieve active products and filter eligible products.
        return insuranceProductRepository.findByActiveTrue()
                .stream()
                .filter(product ->
                        customerAge >= product.getMinEntryAge()
                        && customerAge <= product.getMaxEntryAge()
                )
                .filter(product ->
                        !registeredProductIds.contains(product.getProductId())
                )
                .collect(Collectors.toList());
    }
}
