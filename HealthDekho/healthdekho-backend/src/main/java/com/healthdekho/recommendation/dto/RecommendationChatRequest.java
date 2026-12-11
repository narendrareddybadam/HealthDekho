
package com.healthdekho.recommendation.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record RecommendationChatRequest(

        @NotBlank(message = "Chat message cannot be empty")
        @Size(max = 2000, message = "Chat message cannot exceed 2000 characters")
        String message,

        @NotNull(message = "Conversation history is required")
        @Size(max = 30, message = "Conversation history cannot exceed 30 messages")
        List<@Valid ChatMessage> history

) {

    public record ChatMessage(

            @NotBlank(message = "Message role is required")
            String role,

            @NotBlank(message = "Message content cannot be empty")
            @Size(max = 2000, message = "Message cannot exceed 2000 characters")
            String content

    ) {
    }
}
