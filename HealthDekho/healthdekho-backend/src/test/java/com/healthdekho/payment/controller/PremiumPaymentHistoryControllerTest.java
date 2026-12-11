package com.healthdekho.payment.controller;

import com.healthdekho.payment.dto.PremiumPaymentHistoryResponse;
import com.healthdekho.payment.service.PremiumPaymentHistoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jwt.Jwt;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PremiumPaymentHistoryControllerTest {
    @Mock PremiumPaymentHistoryService service;
    @InjectMocks PremiumPaymentHistoryController controller;

    @Test void shouldReturnHistoryForAuthenticatedCustomer() {
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "none").subject("user@example.com").build();
        List<PremiumPaymentHistoryResponse> response = List.of(mock(PremiumPaymentHistoryResponse.class));
        when(service.getPaymentHistory("user@example.com", "HDP-2026-0001")).thenReturn(response);
        var result = controller.getPaymentHistory(jwt, "HDP-2026-0001");
        assertSame(response, result.getBody());
        verify(service).getPaymentHistory("user@example.com", "HDP-2026-0001");
    }
}
