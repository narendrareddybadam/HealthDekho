package com.healthdekho.auth.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class JwtTokenServiceTest {
    private JwtEncoder encoder;
    private JwtTokenService service;

    @BeforeEach
    void setUp() {
        encoder = mock(JwtEncoder.class);
        service = new JwtTokenService(encoder);
        ReflectionTestUtils.setField(service, "expirationSeconds", 3600L);
    }

    @Test
    void shouldReturnEncodedJwtForCustomerEmail() {
        Jwt jwt = mock(Jwt.class);
        when(jwt.getTokenValue()).thenReturn("signed-token");
        when(encoder.encode(any(JwtEncoderParameters.class))).thenReturn(jwt);

        assertEquals("signed-token", service.generateToken("customer@example.com"));
        verify(encoder).encode(any(JwtEncoderParameters.class));
    }
}
