package com.healthdekho.payment.controller;

import com.healthdekho.payment.dto.PremiumInstallmentResponse;
import com.healthdekho.payment.service.PremiumPaymentScheduleService;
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
class PremiumPaymentScheduleControllerTest {
    @Mock PremiumPaymentScheduleService service;
    @InjectMocks PremiumPaymentScheduleController controller;

    @Test void shouldReturnScheduleForAuthenticatedCustomer() {
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "none").subject("user@example.com").build();
        List<PremiumInstallmentResponse> response = List.of(mock(PremiumInstallmentResponse.class));
        when(service.getPaymentSchedule("user@example.com", "HDP-2026-0001")).thenReturn(response);
        var result = controller.getPaymentSchedule(jwt, "HDP-2026-0001");
        assertSame(response, result.getBody());
        verify(service).getPaymentSchedule("user@example.com", "HDP-2026-0001");
    }
}
