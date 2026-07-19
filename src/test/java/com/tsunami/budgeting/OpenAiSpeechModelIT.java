package com.tsunami.budgeting;

import java.nio.file.Files;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.ai.openai.OpenAiAudioSpeechModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.openai.errors.RateLimitException;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "OPENAI_API_KEY", matches = ".+")
public class OpenAiSpeechModelIT {

    @Autowired
    OpenAiAudioSpeechModel openAiAudioSpeechModel;

    @Test
    public void shouldProduceAudioWhenTextIsProvided() {
        try {
            var response = openAiAudioSpeechModel.call("Hello, this is a test.");
 
            assertTrue(response.length > 0, "Audio response should not be empty");

            var outputFile = Files.createTempFile("openai-speech-test", ".mp3");
            Files.write(outputFile, response);
            System.out.println("Audio file created at: " + outputFile.toAbsolutePath());

        } catch (RateLimitException e) {
            Assumptions.assumeTrue(false, "OpenAI quota/rate limit reached. Skipping integration test.");

        } catch (Exception e) {
            if (e.getCause() instanceof RateLimitException) {
                Assumptions.assumeTrue(false, "OpenAI quota/rate limit reached (wrapped exception). Skipping integration test.");
            }
            fail("Unexpected exception from OpenAI speech integration test: " + e.getClass().getName() + " - " + e.getMessage(), e);
        }
    }
}
