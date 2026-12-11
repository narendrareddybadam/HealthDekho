package com.healthdekho.auth.controller;

import com.healthdekho.auth.dto.LoginRequest;
import com.healthdekho.auth.dto.LoginResponse;
import com.healthdekho.auth.service.AuthenticationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {
    @Mock AuthenticationService service;
    @InjectMocks AuthController controller;

    @Test void shouldReturnLoginResponse() {
        LoginRequest request = mock(LoginRequest.class);
        LoginResponse response = mock(LoginResponse.class);
        when(service.login(request)).thenReturn(response);
        var result = controller.login(request);
        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertSame(response, result.getBody());
        verify(service).login(request);
    }
}
