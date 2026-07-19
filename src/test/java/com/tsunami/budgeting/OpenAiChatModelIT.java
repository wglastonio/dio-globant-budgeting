package com.tsunami.budgeting;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.api.Assumptions;
import com.openai.errors.RateLimitException;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.fail;


@SpringBootTest
@EnabledIfEnvironmentVariable(named = "OPENAI_API_KEY", matches = ".+")

public class OpenAiChatModelIT {

    @Autowired
    OpenAiChatModel openAiChatModel;

    @Test
    void should_return_response_from_openai_chat_model() {
        try {
            var response = openAiChatModel.call("Generate an expense record in JSON format with the following fields: date, category, description, and amount. Generate 3 expense records.");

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
