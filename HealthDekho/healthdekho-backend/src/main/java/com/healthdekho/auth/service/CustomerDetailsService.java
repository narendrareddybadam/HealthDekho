package com.healthdekho.auth.service;

import com.healthdekho.persistence.entity.Customer;
import com.healthdekho.persistence.repository.customer.CustomerRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class CustomerDetailsService implements UserDetailsService {

    private final CustomerRepository customerRepository;
    private final String sharedPasswordHash;

    public CustomerDetailsService(
            CustomerRepository customerRepository,
            PasswordEncoder passwordEncoder,
            @Value("${security.customer.shared-password}") String sharedPassword) {
        this.customerRepository = customerRepository;
        if (sharedPassword == null || sharedPassword.isBlank()) {
            throw new IllegalStateException("The shared customer login secret is not configured.");
        }
        this.sharedPasswordHash = passwordEncoder.encode(sharedPassword);
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Customer customer = customerRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new UsernameNotFoundException("Invalid email or password."));

        return User.withUsername(customer.getEmail())
                .password(sharedPasswordHash)
                .roles("CUSTOMER")
                .build();
    }
}
