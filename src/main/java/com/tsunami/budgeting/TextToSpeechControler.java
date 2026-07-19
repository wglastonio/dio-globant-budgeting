package com.tsunami.budgeting;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.audio.tts.TextToSpeechModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.openai.errors.RateLimitException;


@RestController
@RequestMapping("/api")
public class TextToSpeechControler {

    private static final Logger logger = LoggerFactory.getLogger(TextToSpeechControler.class);

    private final TextToSpeechModel textToSpeechModel;

    public TextToSpeechControler(TextToSpeechModel textToSpeechModel) {
        this.textToSpeechModel = textToSpeechModel;
    }

    @PostMapping(value = "/synthesize")
    public ResponseEntity<ApiResponse> synthesizeTextToSpeech(@RequestBody SynthesizeRequest request) {
        if (request.text() == null || request.text().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                 .body(ApiResponse.error("INVALID_TEXT", "Text must not be empty."));
        }

        try {
            byte[] audio = textToSpeechModel.call(request.text());
            String base64Audio = java.util.Base64.getEncoder().encodeToString(audio);
            return ResponseEntity.ok(ApiResponse.success(base64Audio));

        } catch (RateLimitException e) {
            logger.warn("OpenAI rate limit exceeded");
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                                 .body(ApiResponse.error("RATE_LIMIT_EXCEEDED", "AI provider rate limit exceeded. Try again later."));
        } catch (Exception e) {
            if (e.getCause() instanceof RateLimitException) {
                logger.warn("OpenAI rate limit exceeded (wrapped exception)");
                return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                                     .body(ApiResponse.error("RATE_LIMIT_EXCEEDED", "AI provider rate limit exceeded. Try again later."));
            }

            logger.error("Unexpected error while generating synthesized audio", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body(ApiResponse.error("INTERNAL_ERROR", "An internal error occurred while processing the request."));
        }
    }
    
    public record SynthesizeRequest(String text) {}

    public record ApiResponse(boolean success, String code, String message, String data) {
        public static ApiResponse success(String data) {
            return new ApiResponse(true, null, null, data);
        }

        public static ApiResponse error(String code, String message) {
            return new ApiResponse(false, code, message, null);
        }
    }
}
