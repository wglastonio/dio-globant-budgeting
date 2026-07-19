package com.tsunami.budgeting;

import java.text.Normalizer;
import java.util.Arrays;

import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;

import com.openai.errors.RateLimitException;

import static org.junit.jupiter.api.Assertions.fail;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "OPENAI_API_KEY", matches = ".+")
public class OpenAiTranscriptionModelIT {

    @Autowired
    OpenAiAudioTranscriptionModel openAiAudioTranscriptionModel;

    @ParameterizedTest
    @CsvSource({
        "sample-audio-1.mp3,keyword1|keyword2",
        "sample-audio-2.wav,keyword3|keyword4"
    })
    public void shouldContainExpectedKeywordsInAudioFileTranscription(String fileName, String expectedKeywords) {
        try {
            var audioFile = new ClassPathResource("audios/" + fileName);
            if (!audioFile.exists()) {
                Assumptions.assumeTrue(false, "Audio file not found in test resources. Skipping test case: " + fileName);
                return;
            }

            var transcription = openAiAudioTranscriptionModel.transcribe(audioFile);
            var normalizedTranscription = normalize(transcription);

            assertNotNull(transcription, "Transcription should not be null for file: " + fileName);
            assertFalse(transcription.isBlank(), "Transcription should not be empty for file: " + fileName);

            var keywords = Arrays.stream(expectedKeywords.split("\\|"))
                    .map(keyword -> keyword == null ? "" : keyword.trim())
                    .filter(keyword -> !keyword.isBlank())
                    .map(this::normalize)
                    .toList();

            assertFalse(keywords.isEmpty(), "At least one expected keyword must be provided for file: " + fileName);

            boolean hasAnyExpectedKeyword = keywords.stream()
                    .anyMatch(normalizedTranscription::contains);

            assertTrue(
                    hasAnyExpectedKeyword,
                    "Transcription does not contain any expected keyword for file: " + fileName
                            + " | expected=" + keywords
                            + " | transcription=" + transcription
            );

            System.out.println("Transcription for " + fileName + ": " + transcription);

        } catch (RateLimitException e) {
            Assumptions.assumeTrue(false, "OpenAI quota/rate limit reached. Skipping integration test.");

        } catch (Exception e) {
            if (e.getCause() instanceof RateLimitException) {
                Assumptions.assumeTrue(false, "OpenAI quota/rate limit reached (wrapped exception). Skipping integration test.");
            }
            fail("Unexpected exception from OpenAI transcription integration test: " + e.getClass().getName() + " - " + e.getMessage(), e);
        }
    }

    private String normalize(String value) {
        if (value == null) {
            return "";
        }

        return Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase()
                .trim();
    }
}
