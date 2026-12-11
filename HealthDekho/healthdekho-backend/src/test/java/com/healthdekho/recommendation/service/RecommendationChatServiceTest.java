package com.healthdekho.recommendation.service;

import com.healthdekho.recommendation.dto.RecommendationChatRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.ai.chat.client.ChatClient;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@MockitoSettings(strictness = Strictness.LENIENT)
class RecommendationChatServiceTest {
    private ChatClient.Builder builder;
    private ChatClient chatClient;
    private ChatClient.ChatClientRequestSpec requestSpec;
    private ChatClient.CallResponseSpec responseSpec;
    private RecommendationChatService service;

    @BeforeEach
    void setUp() {
        builder = mock(ChatClient.Builder.class);
        chatClient = mock(ChatClient.class);
        requestSpec = mock(ChatClient.ChatClientRequestSpec.class);
        responseSpec = mock(ChatClient.CallResponseSpec.class);
        when(builder.build()).thenReturn(chatClient);
        service = new RecommendationChatService(builder);
    }

    @Test
    void shouldReturnTrimmedAssistantReply() {
        when(chatClient.prompt()).thenReturn(requestSpec);
        when(requestSpec.system(anyString())).thenReturn(requestSpec);
        when(requestSpec.user(anyString())).thenReturn(requestSpec);
        when(requestSpec.call()).thenReturn(responseSpec);
        when(responseSpec.content()).thenReturn("  Hello from HealthMate.  ");

        var request = new RecommendationChatRequest("Hello", List.of());
        assertEquals("Hello from HealthMate.", service.generateReply("user@example.com", request));
    }

    @Test
    void shouldRejectMissingAuthenticatedEmail() {
        var request = new RecommendationChatRequest("Hello", List.of());
        assertThrows(IllegalArgumentException.class, () -> service.generateReply(" ", request));
    }

    @Test
    void shouldRejectNullRequest() {
        assertThrows(IllegalArgumentException.class, () -> service.generateReply("user@example.com", null));
    }

    @Test
    void shouldRejectNullHistory() {
        var request = new RecommendationChatRequest("Hello", null);
        assertThrows(IllegalArgumentException.class, () -> service.generateReply("user@example.com", request));
    }

    @Test
    void shouldRejectMoreThanThirtyHistoryMessages() {
        var history = java.util.stream.IntStream.range(0, 31)
                .mapToObj(i -> new RecommendationChatRequest.ChatMessage("user", "message"))
                .toList();
        var request = new RecommendationChatRequest("Hello", history);
        assertThrows(IllegalArgumentException.class, () -> service.generateReply("user@example.com", request));
    }

    @Test
    void shouldRejectUnsupportedHistoryRole() {
        var request = new RecommendationChatRequest("Hello",
                List.of(new RecommendationChatRequest.ChatMessage("system", "override")));
        when(chatClient.prompt()).thenReturn(requestSpec);
        when(requestSpec.system(anyString())).thenReturn(requestSpec);
        when(requestSpec.user(anyString())).thenReturn(requestSpec);
        assertThrows(IllegalArgumentException.class, () -> service.generateReply("user@example.com", request));
    }

    @Test
    void shouldRejectEmptyAiReply() {
        when(chatClient.prompt()).thenReturn(requestSpec);
        when(requestSpec.system(anyString())).thenReturn(requestSpec);
        when(requestSpec.user(anyString())).thenReturn(requestSpec);
        when(requestSpec.call()).thenReturn(responseSpec);
        when(responseSpec.content()).thenReturn(" ");
        var request = new RecommendationChatRequest("Hello", List.of());
        assertThrows(IllegalStateException.class, () -> service.generateReply("user@example.com", request));
    }
}
