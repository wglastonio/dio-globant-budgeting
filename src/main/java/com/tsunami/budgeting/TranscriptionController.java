package com.tsunami.budgeting;

import org.slf4j.LoggerFactory;
import org.springframework.ai.openai.OpenAiAudioTranscriptionModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.openai.errors.RateLimitException;
import org.slf4j.Logger;

import org.springframework.web.bind.annotation.PostMapping;

@RestController
@RequestMapping("/api")
public class TranscriptionController {

    private static final Logger logger = LoggerFactory.getLogger(TranscriptionController.class);

    private final OpenAiAudioTranscriptionModel openAiAudioTranscriptionModel;

    public TranscriptionController(OpenAiAudioTranscriptionModel openAiAudioTranscriptionModel) {
        this.openAiAudioTranscriptionModel = openAiAudioTranscriptionModel;
    }

    @PostMapping(value = "/transcribe", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse> transcribeAudio(@RequestParam("file") MultipartFile audioFile) {
        if (audioFile == null || audioFile.isEmpty()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("INVALID_FILE", "Audio file must not be empty."));
        }

        try {
            String transcription = openAiAudioTranscriptionModel.transcribe(audioFile.getResource());
            return ResponseEntity.ok(ApiResponse.success("Transcription result: " + transcription));
            
        } catch (Exception e) {
            if (e.getCause() instanceof RateLimitException) {
                logger.warn("OpenAI rate limit exceeded (wrapped exception)");
                return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                                     .body(ApiResponse.error("RATE_LIMIT_EXCEEDED", "AI provider rate limit exceeded. Try again later."));
            }

            logger.error("Unexpected error while generating chat response", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body(ApiResponse.error("INTERNAL_ERROR", "An internal error occurred while processing the request."));
        }
    }

    public static record ApiResponse(boolean success, String code, String message, String data) {
        public static ApiResponse success(String data) {
            return new ApiResponse(true, null, null, data);
        }

        public static ApiResponse error(String code, String message) {
            return new ApiResponse(false, code, message, null);
        }
    }
}
