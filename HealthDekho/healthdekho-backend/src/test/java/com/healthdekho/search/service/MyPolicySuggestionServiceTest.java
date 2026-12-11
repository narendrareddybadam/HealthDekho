package com.healthdekho.search.service;

import com.healthdekho.persistence.entity.*;
import com.healthdekho.persistence.repository.customer.CustomerRepository;
import com.healthdekho.persistence.repository.policy.CustomerPolicyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MyPolicySuggestionServiceTest {
    @Mock private CustomerRepository customers;
    @Mock private CustomerPolicyRepository policies;
    @InjectMocks private MyPolicySuggestionService service;
    @Test void shouldReturnCustomerPoliciesSortedByPolicyNumber() {
        Customer c=mock(Customer.class); when(c.getCustomerId()).thenReturn(9L);
        when(customers.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.of(c));
        CustomerPolicy b=policy("POL-B","Secure B"),a=policy("POL-A","Secure A");
        when(policies.findByCustomer_CustomerId(9L)).thenReturn(List.of(b,a));
        var result=service.getMyPolicies("user@example.com");
        assertEquals(2,result.size()); assertEquals("POL-A",result.get(0).policyIdentifier()); assertEquals("POL-B",result.get(1).policyIdentifier());
    }
    @Test void shouldReturnEmptyListWhenCustomerHasNoPolicies() {
        Customer c=mock(Customer.class); when(c.getCustomerId()).thenReturn(9L);
        when(customers.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.of(c));
        when(policies.findByCustomer_CustomerId(9L)).thenReturn(List.of());
        assertTrue(service.getMyPolicies("user@example.com").isEmpty());
    }
    @Test void shouldRejectUnknownCustomer() {
        when(customers.findByEmailIgnoreCase("user@example.com")).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class,()->service.getMyPolicies("user@example.com")); verifyNoInteractions(policies);
    }
    private CustomerPolicy policy(String number,String name) {
        InsuranceProduct product=mock(InsuranceProduct.class); when(product.getPolicyName()).thenReturn(name); when(product.getPolicyType()).thenReturn("HEALTH");
        CustomerPolicy p=mock(CustomerPolicy.class); when(p.getPolicyNumber()).thenReturn(number); when(p.getInsuranceProduct()).thenReturn(product); return p;
    }
}
