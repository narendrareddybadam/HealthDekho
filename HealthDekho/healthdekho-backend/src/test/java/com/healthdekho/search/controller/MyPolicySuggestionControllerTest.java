package com.healthdekho.search.controller;

import com.healthdekho.search.dto.MyPolicySuggestionResponse;
import com.healthdekho.search.service.MyPolicySuggestionService;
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
class MyPolicySuggestionControllerTest {
    @Mock MyPolicySuggestionService service;
    @InjectMocks MyPolicySuggestionController controller;

    @Test void shouldUseAuthenticatedSubjectForSuggestions() {
        Jwt jwt = Jwt.withTokenValue("token").header("alg", "none").subject("user@example.com").build();
        List<MyPolicySuggestionResponse> response = List.of(mock(MyPolicySuggestionResponse.class));
        when(service.getMyPolicies("user@example.com")).thenReturn(response);
        var result = controller.getMyPolicies(jwt);
        assertSame(response, result.getBody());
        verify(service).getMyPolicies("user@example.com");
    }
}
