
package com.healthdekho.auth.service;

import com.healthdekho.persistence.entity.Customer;
import com.healthdekho.persistence.repository.customer.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerDetailsServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    private CustomerDetailsService customerDetailsService;
    private Customer customer;

    @BeforeEach
    void setUp() {
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

        customerDetailsService = new CustomerDetailsService(
                customerRepository,
                passwordEncoder,
                "test-shared-password"
        );

        customer = new Customer();
        customer.setEmail("test@example.com");
        customer.setFullName("Test Customer");
    }

    @Test
    void shouldLoadCustomerSuccessfully() {
        when(customerRepository.findByEmailIgnoreCase(
                "test@example.com"
        )).thenReturn(Optional.of(customer));

        UserDetails userDetails =
                customerDetailsService.loadUserByUsername(
                        "test@example.com"
                );

        assertNotNull(userDetails);
        assertEquals("test@example.com", userDetails.getUsername());
        assertTrue(userDetails.isEnabled());
        assertTrue(userDetails.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_CUSTOMER")));

        verify(customerRepository)
                .findByEmailIgnoreCase("test@example.com");
    }

    @Test
    void shouldThrowExceptionWhenCustomerDoesNotExist() {
        when(customerRepository.findByEmailIgnoreCase(
                "unknown@example.com"
        )).thenReturn(Optional.empty());

        assertThrows(
                UsernameNotFoundException.class,
                () -> customerDetailsService.loadUserByUsername(
                        "unknown@example.com"
                )
        );
    }
}
