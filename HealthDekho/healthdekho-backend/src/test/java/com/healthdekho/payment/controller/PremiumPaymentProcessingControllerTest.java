package com.healthdekho.payment.controller;

import com.healthdekho.payment.dto.PremiumPaymentRequest;
import com.healthdekho.payment.dto.PremiumPaymentResponse;
import com.healthdekho.payment.service.PremiumPaymentProcessingService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PremiumPaymentProcessingControllerTest {
    @Mock PremiumPaymentProcessingService service;
    @InjectMocks PremiumPaymentProcessingController controller;

    @Test void shouldReturnCreatedForProcessedPayment() {
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "none").subject("user@example.com").build();
        PremiumPaymentRequest request = mock(PremiumPaymentRequest.class);
        List<PremiumPaymentResponse> response = List.of(mock(PremiumPaymentResponse.class));
        when(service.processPayment("user@example.com", "HDP-2026-0001", request)).thenReturn(response);
        var result = controller.processPayment(jwt, "HDP-2026-0001", request);
        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertSame(response, result.getBody());
        verify(service).processPayment("user@example.com", "HDP-2026-0001", request);
    }
}
