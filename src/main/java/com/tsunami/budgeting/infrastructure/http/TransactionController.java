package com.tsunami.budgeting.infrastructure.http;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.List;

import org.springframework.ai.audio.transcription.TranscriptionModel;
import org.springframework.ai.audio.tts.TextToSpeechModel;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import com.openai.errors.RateLimitException;
import com.tsunami.budgeting.application.ListTransactionsByCategoryUseCase;
import com.tsunami.budgeting.application.PersistTransactionUseCase;
import com.tsunami.budgeting.domain.Category;
import com.tsunami.budgeting.infrastructure.http.request.TransactionRequest;
import com.tsunami.budgeting.infrastructure.http.response.TransactionResponse;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


@RestController
@RequestMapping("/transactions")
public class TransactionController {
    private final PersistTransactionUseCase persistTransactionUseCase;
    private final ListTransactionsByCategoryUseCase listTransactionsByCategoryUseCase;
    private final TranscriptionModel transcriptionModel;
    private final ChatClient chatClient;
    private final TextToSpeechModel textToSpeechModel;

    public TransactionController(PersistTransactionUseCase persistTransactionUseCase, ListTransactionsByCategoryUseCase listTransactionsByCategoryUseCase, TranscriptionModel transcriptionModel, @Value("classpath:/prompts/system_prompt_1.st") Resource systemPromptResource, ChatClient.Builder chatClientBuilder, TextToSpeechModel textToSpeechModel) throws IOException {
        this.persistTransactionUseCase = persistTransactionUseCase;
        this.listTransactionsByCategoryUseCase = listTransactionsByCategoryUseCase;
        this.transcriptionModel = transcriptionModel;
        this.chatClient = chatClientBuilder
        .defaultSystem(systemPromptResource.getContentAsString(Charset.defaultCharset()))
        .defaultTools(persistTransactionUseCase, listTransactionsByCategoryUseCase)
        .build();
        this.textToSpeechModel = textToSpeechModel;
    }

    @PostMapping("/")
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponse createTransaction(@RequestBody TransactionRequest request) {
        var transactionOutput = persistTransactionUseCase.execute(request.toInput());
        return TransactionResponse.fromDomain(transactionOutput);
    }
    
    @GetMapping("/{categoryId}")
    @ResponseStatus(HttpStatus.OK)
    public List<TransactionResponse> readTransactionResponses(@PathVariable Category categoryId) {
        var transactionOutputs = listTransactionsByCategoryUseCase.execute(categoryId);
        return transactionOutputs.stream()
                .map(TransactionResponse::fromDomain)
                .toList();
    }
    
    @PostMapping(value = "/ai", consumes = MediaType.MULTIPART_FORM_DATA_VALUE, produces = "audio/mp3")
    ResponseEntity<Resource> transcribeAudio(@RequestParam("file") MultipartFile audioFile) {
        if (audioFile == null || audioFile.isEmpty()) {
            return new ResponseEntity<Resource>(new ByteArrayResource("Audio must not be empty.".getBytes()), HttpStatus.BAD_REQUEST);
        }

        try {
            var transcription = audioFile.getResource();
            var transcriptionResult = transcriptionModel.transcribe(transcription);
            var chatResponse = chatClient.prompt().user(transcriptionResult).call().content();

            byte[] audioBytes = textToSpeechModel.call(chatResponse);
            var audioFileResponse = new ByteArrayResource(audioBytes);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename("audioResponse.mp3").build().toString())
                    .body(audioFileResponse);
            
        } catch (Exception e) {
            if (e.getCause() instanceof RateLimitException) {
                return new ResponseEntity<Resource>(new ByteArrayResource("AI provider rate limit exceeded. Try again later.".getBytes()), HttpStatus.TOO_MANY_REQUESTS);
            }

            return new ResponseEntity<Resource>(new ByteArrayResource("An internal error occurred while processing the request.".getBytes()), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
