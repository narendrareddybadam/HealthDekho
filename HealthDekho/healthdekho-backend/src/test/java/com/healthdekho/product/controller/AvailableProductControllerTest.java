package com.healthdekho.product.controller;

import com.healthdekho.product.dto.AvailableProductResponse;
import com.healthdekho.product.service.AvailableProductService;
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
class AvailableProductControllerTest {
    @Mock AvailableProductService service;
    @InjectMocks AvailableProductController controller;

    @Test void shouldUseAuthenticatedSubjectAndReturnProducts() {
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "none")
                .subject("user@example.com").build();
        List<AvailableProductResponse> response = List.of(mock(AvailableProductResponse.class));
        when(service.getAvailableProducts("user@example.com")).thenReturn(response);
        var result = controller.getAvailableProducts(jwt);
        assertSame(response, result.getBody());
        verify(service).getAvailableProducts("user@example.com");
    }
}
