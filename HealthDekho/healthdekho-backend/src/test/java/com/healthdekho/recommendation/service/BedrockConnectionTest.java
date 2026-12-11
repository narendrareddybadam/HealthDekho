
package com.healthdekho.recommendation.service;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class BedrockConnectionTest {

    private final ChatClient chatClient;

    @Autowired
    BedrockConnectionTest(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    @Test
    void shouldConnectToClaudeThroughSpringAI() {

        String response = chatClient.prompt()
                .user("Reply with exactly: Spring AI Claude connection successful")
                .call()
                .content();

        assertNotNull(response);
        assertTrue(
                response.contains("Spring AI Claude connection successful"),
                "Claude did not return the expected response"
        );

        System.out.println("Claude response: " + response);
    }
}
