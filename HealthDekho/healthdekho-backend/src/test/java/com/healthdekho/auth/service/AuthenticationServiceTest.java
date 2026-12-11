
package com.healthdekho.auth.service;

import com.healthdekho.auth.dto.LoginRequest;
import com.healthdekho.auth.dto.LoginResponse;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtTokenService jwtTokenService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthenticationService authenticationService;

    @Test
    void shouldGenerateJwtAfterSuccessfulLogin() {

        LoginRequest request =
                new LoginRequest("test@example.com", "password123");

        when(authenticationManager.authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ))).thenReturn(authentication);

        when(authentication.getName())
                .thenReturn("test@example.com");

        when(jwtTokenService.generateToken("test@example.com"))
                .thenReturn("sample.jwt.token");

        LoginResponse response =
                authenticationService.login(request);

        assertNotNull(response);
        assertEquals("sample.jwt.token", response.accessToken());
        assertEquals("Bearer", response.tokenType());

        verify(jwtTokenService)
                .generateToken("test@example.com");
    }

    @Test
    void shouldRejectInvalidCredentials() {

        LoginRequest request =
                new LoginRequest("test@example.com", "wrongpassword");

        when(authenticationManager.authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ))).thenThrow(
                new BadCredentialsException("Bad credentials")
        );

        assertThrows(
                BadCredentialsException.class,
                () -> authenticationService.login(request)
        );

        verify(jwtTokenService, never()).generateToken(anyString());
    }
}
