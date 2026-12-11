package com.healthdekho.recommendation.controller;

import com.healthdekho.recommendation.dto.RecommendationChatRequest;
import com.healthdekho.recommendation.service.RecommendationChatService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RecommendationChatControllerTest {
    @Mock RecommendationChatService service;
    @InjectMocks RecommendationChatController controller;

    @Test void shouldReturnAssistantReplyForAuthenticatedUser() {
        var authentication = new UsernamePasswordAuthenticationToken("user@example.com", "N/A", java.util.List.of());
        RecommendationChatRequest request = mock(RecommendationChatRequest.class);
        when(service.generateReply("user@example.com", request)).thenReturn("Hello");
        var result = controller.chat(request, authentication);
        assertEquals("Hello", result.getBody().reply());
        verify(service).generateReply("user@example.com", request);
    }
}
