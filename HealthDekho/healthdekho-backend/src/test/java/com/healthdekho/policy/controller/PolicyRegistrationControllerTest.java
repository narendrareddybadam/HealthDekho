package com.healthdekho.policy.controller;

import com.healthdekho.policy.dto.PolicyPreviewResponse;
import com.healthdekho.policy.dto.PolicyRegistrationResponse;
import com.healthdekho.policy.service.PolicyPreviewService;
import com.healthdekho.policy.service.PolicyRegistrationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PolicyRegistrationControllerTest {
    @Mock PolicyRegistrationService registrationService;
    @Mock PolicyPreviewService previewService;
    @InjectMocks PolicyRegistrationController controller;

    @Test void shouldReturnPreviewForAuthenticatedCustomer() {
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "none").subject("user@example.com").build();
        PolicyPreviewResponse response = mock(PolicyPreviewResponse.class);
        when(previewService.generatePreview("user@example.com", "HLT-01")).thenReturn(response);
        var result = controller.previewPolicy(jwt, "HLT-01");
        assertSame(response, result.getBody());
        verify(previewService).generatePreview("user@example.com", "HLT-01");
    }

    @Test void shouldReturnCreatedAfterRegistration() {
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "none").subject("user@example.com").build();
        PolicyRegistrationResponse response = mock(PolicyRegistrationResponse.class);
        when(registrationService.registerPolicy("user@example.com", "HLT-01")).thenReturn(response);
        var result = controller.registerPolicy(jwt, "HLT-01");
        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertSame(response, result.getBody());
    }
}
