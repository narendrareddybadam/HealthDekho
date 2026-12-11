
package com.healthdekho.product.service;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.healthdekho.persistence.entity.Customer;
import com.healthdekho.persistence.entity.CustomerPolicy;
import com.healthdekho.persistence.entity.InsuranceProduct;

import com.healthdekho.persistence.repository.customer.CustomerRepository;
import com.healthdekho.persistence.repository.policy.CustomerPolicyRepository;
import com.healthdekho.persistence.repository.product.InsuranceProductRepository;

import com.healthdekho.product.dto.AvailableProductResponse;

import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AvailableProductService {

    private final CustomerRepository customerRepository;
    private final CustomerPolicyRepository customerPolicyRepository;
    private final InsuranceProductRepository insuranceProductRepository;

    public AvailableProductService(
            CustomerRepository customerRepository,
            CustomerPolicyRepository customerPolicyRepository,
            InsuranceProductRepository insuranceProductRepository) {

        this.customerRepository = customerRepository;
        this.customerPolicyRepository = customerPolicyRepository;
        this.insuranceProductRepository = insuranceProductRepository;
    }

    @Transactional(readOnly = true)
    public List<AvailableProductResponse> getAvailableProducts(String email) {

        // Step 1: Find the authenticated customer.
        Customer customer = customerRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("Customer not found"));

        // Step 2: Validate customer date of birth.
        if (customer.getDateOfBirth() == null
                || customer.getDateOfBirth().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Valid customer date of birth is required");
        }

        // Step 3: Calculate customer age on the current date.
        int customerAge = Period.between(
                customer.getDateOfBirth(),
                LocalDate.now()
        ).getYears();

        // Step 4: Retrieve the customer's existing policies.
        List<CustomerPolicy> existingPolicies =
                customerPolicyRepository.findByCustomer_CustomerId(
                        customer.getCustomerId());

        // Step 5: Collect product IDs already registered.
        Set<Long> registeredProductIds = existingPolicies.stream()
                .map(policy -> policy.getInsuranceProduct().getProductId())
                .collect(Collectors.toSet());

        // Step 6: Retrieve active products.
        List<InsuranceProduct> availableProducts =
                insuranceProductRepository.findByActiveTrue();

        // Step 7: Exclude registered and age-ineligible products.
        return availableProducts.stream()
                .filter(product ->
                        !registeredProductIds.contains(product.getProductId()))
                .filter(product ->
                        isCustomerEligible(customerAge, product))
                .map(this::convertToResponse)
                .toList();
    }

    /**
     * Checks whether the customer's age falls within
     * the product's inclusive entry-age limits.
     */
    private boolean isCustomerEligible(
            int customerAge,
            InsuranceProduct product) {

        Integer minimumAge = product.getMinEntryAge();
        Integer maximumAge = product.getMaxEntryAge();

        if (minimumAge == null || maximumAge == null
                || minimumAge < 0 || maximumAge < minimumAge) {
            return false;
        }

        return customerAge >= minimumAge
                && customerAge <= maximumAge;
    }

    private AvailableProductResponse convertToResponse(
            InsuranceProduct product) {

        return new AvailableProductResponse(
                product.getProductCode(),
                product.getPolicyName(),
                product.getPolicyType(),
                product.getTermMonths(),
                product.getSumInsured(),
                product.getPremiumFrequency(),
                product.getPremiumAmount()
        );
    }
}
