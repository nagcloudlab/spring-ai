package com.example.springai.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/ai")
public class SimpleAiController {

    private final ChatClient chatClient;

    public SimpleAiController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    /**
     * Simple chat endpoint - GET request with query parameter
     * Example: GET /ai/chat?message=Hello
     */
    @GetMapping("/chat")
    public String chat(@RequestParam String message) {
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }

    /**
     * Simple chat endpoint - POST request with JSON body
     * Example: POST /ai/chat with body: {"message": "Hello"}
     */
    @PostMapping("/chat")
    public Map<String, String> chatPost(@RequestBody Map<String, String> request) {
        String response = chatClient.prompt()
                .user(request.get("message"))
                .call()
                .content();
        
        return Map.of(
                "message", request.get("message"),
                "response", response
        );
    }

    /**
     * Chat with system message (assistant personality)
     * Example: GET /ai/assistant?question=What is Java?
     */
    @GetMapping("/assistant")
    public String assistant(@RequestParam String question) {
        return chatClient.prompt()
                .system("You are a helpful technical assistant. " +
                        "Provide concise, accurate answers. " +
                        "Use simple language and examples where helpful.")
                .user(question)
                .call()
                .content();
    }

    /**
     * Creative writing with high temperature
     * Example: GET /ai/creative?topic=robots
     */
    @GetMapping("/creative")
    public String creative(@RequestParam String topic) {
        return chatClient.prompt()
                .user("Write a creative short story about: " + topic)
                .options(OpenAiChatOptions.builder()
                        .withTemperature(0.9)
                        .withMaxTokens(300)
                        .build())
                .call()
                .content();
    }

    /**
     * Precise/factual responses with low temperature
     * Example: GET /ai/factual?question=What is the capital of France?
     */
    @GetMapping("/factual")
    public String factual(@RequestParam String question) {
        return chatClient.prompt()
                .system("You are a precise assistant. Provide only factual, " +
                        "accurate information. Be concise.")
                .user(question)
                .options(OpenAiChatOptions.builder()
                        .withTemperature(0.1)
                        .withMaxTokens(200)
                        .build())
                .call()
                .content();
    }

    /**
     * Language translator
     * Example: GET /ai/translate?text=Hello World&targetLanguage=Spanish
     */
    @GetMapping("/translate")
    public Map<String, String> translate(
            @RequestParam String text,
            @RequestParam String targetLanguage) {
        
        String translation = chatClient.prompt()
                .system("You are a professional translator.")
                .user("Translate the following text to " + targetLanguage + ": " + text)
                .call()
                .content();
        
        return Map.of(
                "originalText", text,
                "targetLanguage", targetLanguage,
                "translation", translation
        );
    }

    /**
     * Code explainer
     * Example: POST /ai/explain-code with body: {"code": "public class Hello {}"}
     */
    @PostMapping("/explain-code")
    public Map<String, String> explainCode(@RequestBody Map<String, String> request) {
        String code = request.get("code");
        
        String explanation = chatClient.prompt()
                .system("You are a programming instructor. " +
                        "Explain code clearly and concisely.")
                .user("Explain this code:\n\n" + code)
                .call()
                .content();
        
        return Map.of(
                "code", code,
                "explanation", explanation
        );
    }

    /**
     * Summarizer
     * Example: POST /ai/summarize with body: {"text": "long text here"}
     */
    @PostMapping("/summarize")
    public Map<String, String> summarize(@RequestBody Map<String, String> request) {
        String text = request.get("text");
        
        String summary = chatClient.prompt()
                .system("You are an expert at summarization. " +
                        "Create concise, accurate summaries.")
                .user("Summarize the following text:\n\n" + text)
                .options(OpenAiChatOptions.builder()
                        .withTemperature(0.3)
                        .withMaxTokens(200)
                        .build())
                .call()
                .content();
        
        return Map.of(
                "originalLength", String.valueOf(text.length()),
                "summary", summary
        );
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of(
                "status", "UP",
                "message", "Spring AI is running"
        );
    }
}
