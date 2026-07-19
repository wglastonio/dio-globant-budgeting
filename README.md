# Budgeting API with Spring AI

This project is a portfolio-ready Spring Boot API that demonstrates how to deliver AI-powered user experiences with Spring AI and OpenAI.

It showcases two high-impact capabilities commonly requested in digital products:

- Conversational responses from natural-language prompts
- Text-to-speech synthesis for voice-enabled interactions

The implementation is intentionally clean and easy to extend, so it can be used as:

- A technical showcase in a backend/API portfolio
- A reference architecture for AI feature discovery
- A starter foundation for production-ready AI services

## Tech Stack

- Java 25
- Spring Boot 4.1.0
- Spring Web
- Spring AI 2.0.0 (OpenAI starter)
- Gradle

## Project Structure

- `src/main/java/com/tsunami/budgeting/BudgetingApplication.java`: Application entry point.
- `src/main/java/com/tsunami/budgeting/ChatModelController.java`: REST controller using `OpenAiChatModel` directly.
- `src/main/java/com/tsunami/budgeting/ChatClientController.java`: REST controller using the higher-level `ChatClient` abstraction.
- `src/main/java/com/tsunami/budgeting/TextToSpeechControler.java`: REST controller for text-to-speech synthesis.
- `src/main/resources/application.properties`: Application and OpenAI configuration.
- `src/test/java/com/tsunami/budgeting/BudgetingApplicationTests.java`: Spring context smoke test.
- `src/test/java/com/tsunami/budgeting/OpenAiChatModelIT.java`: Integration test using OpenAI.

## Use Cases

- AI copilots inside customer or employee portals
- Voice-friendly experiences for accessibility and engagement
- Rapid proof-of-concepts to validate GenAI product ideas
- Team onboarding accelerator for Spring AI projects

## How It Works

### 1) Application Startup

`BudgetingApplication` starts Spring Boot. During startup, Spring auto-configures required beans from dependencies.

Because the project includes `spring-ai-starter-model-openai`, Spring AI auto-creates `OpenAiChatModel`, `ChatClient`, and `TextToSpeechModel` and injects them where needed.

### 2) OpenAI Configuration

The following properties are used:

- `spring.ai.openai.api-key=${OPENAI_API_KEY}`
- `spring.ai.openai.chat.model=gpt-4o-mini`

`OPENAI_API_KEY` must be set in your environment.

### 3) API Endpoints

All endpoints share the same standardized JSON response schema:

```json
{
  "success": true,
  "code": null,
  "message": null,
  "data": "..."
}
```

On errors:

```json
{
  "success": false,
  "code": "ERROR_CODE",
  "message": "Sanitized message",
  "data": null
}
```

HTTP status mapping (all endpoints):

| Status | Meaning |
|---|---|
| `200 OK` | Successful response |
| `400 Bad Request` | Missing/blank input |
| `429 Too Many Requests` | OpenAI rate limit (direct or wrapped) |
| `500 Internal Server Error` | Unexpected failures |

No raw provider error message is ever exposed to clients.

---

#### `GET /api/chat-model?prompt=...`

Controller: `ChatModelController`  
Uses: `OpenAiChatModel` (low-level model API)

1. Validates prompt.
2. Calls `openAiChatModel.call(prompt)`.
3. Returns the model response in `data`.

Example request:
```
GET /api/chat-model?prompt=Hello
```

---

#### `GET /api/chat-client?prompt=...`

Controller: `ChatClientController`  
Uses: `ChatClient` (higher-level fluent API)

1. Validates prompt.
2. Calls `chatClient.prompt().user(prompt).call().content()`.
3. Returns the model response in `data`.

Example request:
```
GET /api/chat-client?prompt=Hello
```

---

#### `POST /api/synthesize`

Controller: `TextToSpeechControler`  
Uses: `TextToSpeechModel`

1. Validates text.
2. Calls `textToSpeechModel.call(text)`.
3. Returns the audio as a Base64-encoded string in `data`.

Example request:
```json
POST /api/synthesize
Content-Type: application/json

{
  "text": "Olá, como vai você?"
}
```

The client can decode the Base64 string to get the raw MP3 audio bytes.

## Response Contract

The API follows a unified response envelope to simplify frontend integration and reduce client-side branching logic:

- `success`: Indicates whether the request completed successfully.
- `code`: Optional domain error code for machine-readable handling.
- `message`: Optional sanitized message safe for UI/logging.
- `data`: Endpoint payload (generated text, audio Base64, or `null` on error).

This contract supports faster client development and clearer error observability across channels.

## Tests

### BudgetingApplicationTests

- Ensures Spring context loads correctly.

### OpenAiChatModelIT

- Runs only when `OPENAI_API_KEY` is present.
- Calls the real OpenAI model and asserts non-null response.
- Skips test on direct/wrapped rate-limit exceptions.
- Fails the build on unknown exceptions.

## Run

```bash
./gradlew bootRun
```

Windows PowerShell:

```powershell
.\gradlew bootRun
```

## Test

Run all tests:

```bash
./gradlew test
```

Run OpenAI integration test only:

```bash
./gradlew test --tests "com.tsunami.budgeting.OpenAiChatModelIT"
```

## Notes

- Chat endpoints currently use GET with query parameter `prompt`. For larger or sensitive payloads, POST with JSON body is recommended.
- The TTS endpoint returns MP3 bytes as a Base64 string inside the unified JSON response.

## Next Improvements

- Add POST-based chat endpoints for stronger API ergonomics and security posture.
- Introduce DTO contracts and OpenAPI docs for consumer self-service.
- Add resilience patterns (retry, backoff, circuit breaker) for provider stability.
- Add authentication and rate limiting for controlled external exposure.
