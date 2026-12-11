
package com.healthdekho.customer.service;

import com.healthdekho.customer.dto.CustomerProfileResponse;
import com.healthdekho.persistence.entity.Customer;
import com.healthdekho.persistence.repository.customer.CustomerRepository;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerProfileService {

    private final CustomerRepository customerRepository;

    public CustomerProfileService(
            CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Transactional(readOnly = true)
    public CustomerProfileResponse getCustomerProfile(
            Authentication authentication) {

        String email = authentication.getName();

        Customer customer = customerRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Authenticated customer not found."
                        )
                );

       return new CustomerProfileResponse(
    customer.getFullName(),
    customer.getEmail(),
    customer.getDateOfBirth(),
    customer.getPhone()
);
    }
}
