package com.healthdekho.recommendation.controller;

import com.healthdekho.recommendation.dto.InsuranceRecommendationRequest;
import com.healthdekho.recommendation.dto.InsuranceRecommendationResponse;
import com.healthdekho.recommendation.service.InsuranceRecommendationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InsuranceRecommendationControllerTest {
    @Mock InsuranceRecommendationService service;
    @InjectMocks InsuranceRecommendationController controller;

    @Test void shouldGenerateRecommendationsForAuthenticatedUser() {
        var authentication = new UsernamePasswordAuthenticationToken("user@example.com", "N/A");
        InsuranceRecommendationRequest request = mock(InsuranceRecommendationRequest.class);
        InsuranceRecommendationResponse response = mock(InsuranceRecommendationResponse.class);
        when(service.generateRecommendations("user@example.com", request)).thenReturn(response);
        var result = controller.generateRecommendations(request, authentication);
        assertSame(response, result.getBody());
        verify(service).generateRecommendations("user@example.com", request);
    }
}
