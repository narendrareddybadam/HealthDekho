
package com.healthdekho.recommendation.controller;

import com.healthdekho.recommendation.dto.RecommendationChatRequest;
import com.healthdekho.recommendation.dto.RecommendationChatResponse;
import com.healthdekho.recommendation.service.RecommendationChatService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer/recommendations")
public class RecommendationChatController {

    private final RecommendationChatService chatService;

    public RecommendationChatController(
            RecommendationChatService chatService) {

        this.chatService = chatService;
    }

    @PostMapping("/chat")
    public ResponseEntity<RecommendationChatResponse> chat(
            @Valid @RequestBody RecommendationChatRequest request,
            Authentication authentication) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalArgumentException(
                    "Customer authentication is required"
            );
        }

        String authenticatedEmail = authentication.getName();

        String reply = chatService.generateReply(
                authenticatedEmail,
                request
        );

        return ResponseEntity.ok(
                new RecommendationChatResponse(reply)
        );
    }
}
