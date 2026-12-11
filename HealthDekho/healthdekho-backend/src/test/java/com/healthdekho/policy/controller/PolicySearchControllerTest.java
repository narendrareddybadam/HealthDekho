package com.healthdekho.policy.controller;

import com.healthdekho.policy.dto.PolicySearchResponse;
import com.healthdekho.policy.service.PolicySearchService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PolicySearchControllerTest {
    @Mock PolicySearchService service;
    @InjectMocks PolicySearchController controller;

    @Test void shouldSearchWithinAuthenticatedCustomerContext() {
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "none")
                .subject("user@example.com").build();
        PolicySearchResponse response = mock(PolicySearchResponse.class);
        when(service.searchPolicy("user@example.com", "HDP-2026-0001")).thenReturn(response);
        var result = controller.searchPolicy(jwt, "HDP-2026-0001");
        assertSame(response, result.getBody());
        verify(service).searchPolicy("user@example.com", "HDP-2026-0001");
    }
}
