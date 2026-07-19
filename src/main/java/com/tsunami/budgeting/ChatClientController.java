package com.tsunami.budgeting;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.openai.errors.RateLimitException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api")
public class ChatClientController {

    private static final Logger logger = LoggerFactory.getLogger(ChatClientController.class);

    private final ChatClient chatClient;

    public ChatClientController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/chat-client")
    public ResponseEntity<ApiResponse> chat(@RequestParam String prompt) {
        if (prompt == null || prompt.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                 .body(ApiResponse.error("INVALID_PROMPT", "Prompt must not be empty."));
        }

        try {
            String chatResponse = chatClient.prompt().user(prompt).call().content();
            return ResponseEntity.ok(ApiResponse.success(chatResponse));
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

            logger.error("Unexpected error while generating chat response", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body(ApiResponse.error("INTERNAL_ERROR", "An internal error occurred while processing the request."));
        }
    }
    
    public record ApiResponse(boolean success, String code, String message, String data) {
        public static ApiResponse success(String data) {
            return new ApiResponse(true, null, null, data);
        }

        public static ApiResponse error(String code, String message) {
            return new ApiResponse(false, code, message, null);
        }
    }    
}
