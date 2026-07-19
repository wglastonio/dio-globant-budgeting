package com.tsunami.budgeting;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.openai.errors.RateLimitException;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.fail;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "OPENAI_API_KEY", matches = ".+")
public class OpenAiChatClientIT {

    @Autowired
    OpenAiChatModel openAiChatModel;

    @Test
    void should_executeSum_when_called() {
        try {
            var chatClient = ChatClient.builder(openAiChatModel)
                                   .defaultSystem("You are a math assistant. You can perform basic arithmetic operations like addition, subtraction, multiplication, and division.")
                                   .build();
            
            var response = chatClient.prompt("What is the sum of 2 + 2?")
                                     .call()
                                     .content();

            assertNotNull(response);
            System.out.println("Response: " + response);

        } catch (RateLimitException e) {
            Assumptions.assumeTrue(false, "OpenAI quota/rate limit reached. Skipping integration test.");

        } catch (Exception e) {
            if (e.getCause() instanceof RateLimitException) {
                Assumptions.assumeTrue(false, "OpenAI quota/rate limit reached (wrapped exception). Skipping integration test.");
            }
            fail("Unexpected exception from OpenAI integration test: " + e.getClass().getName() + " - " + e.getMessage(), e);
        }
    }
}
