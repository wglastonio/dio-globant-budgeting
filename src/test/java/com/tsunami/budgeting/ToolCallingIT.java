package com.tsunami.budgeting;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.openai.errors.RateLimitException;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.fail;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "OPENAI_API_KEY", matches = ".+")
public class ToolCallingIT {

    @Autowired
    OpenAiChatModel openAiChatModel;

    static class MathTools {
        @Tool(name = "sum", description = "Calculates the sum of two integers and returns the result")
        public int sum(int a, int b) {
            return a + b;
        }
        
        @Tool(name = "multiply", description = "Multiplies two integers together and returns the result")
        public int multiply(int a, int b) {
            return a * b;
        }

        @Tool(name = "subtract", description = "Subtracts the second integer from the first and returns the result")
        public int subtract(int a, int b) {
            return a - b;
        }

        @Tool(name = "divide", description = "Divides the first integer by the second and returns the result, throws exception if divisor is zero")
        public int divide(int a, int b) {
            if (b == 0) {
                throw new IllegalArgumentException("Cannot divide by zero");
            }
            return a / b;
        }
    }

    @Test
    void should_executeSum_when_called() {
        try {
            var chatClient = ChatClient.builder(openAiChatModel)
                                       .defaultSystem("You are a math assistant. You can perform basic arithmetic operations like addition, subtraction, multiplication, and division.")
                                       .defaultTools(new MathTools())
                                       .build();
            
            var response = chatClient.prompt("What is the sum of 5 and 7? Then subtract 3 from the result, multiply by 2, and finally divide by 4.")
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
