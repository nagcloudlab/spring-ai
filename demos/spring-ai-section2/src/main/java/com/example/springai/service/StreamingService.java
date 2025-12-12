package com.example.springai.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono; // 0 or 1 item
import reactor.core.publisher.Flux; // 0 to N items

import java.time.Duration;

/**
 * Demonstrates streaming responses for real-time output
 */
@Service
@Slf4j
public class StreamingService {
    
    private final ChatClient chatClient;
    
    public StreamingService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }
    
    /**
     * Basic streaming response
     * Returns a Flux that emits chunks of text as they arrive
     */
    public Flux<String> streamResponse(String message) {
        log.info("Starting stream for message");
        
        return chatClient.prompt()
            .user(message)
            .stream()
            .content();
    }
    
    /**
     * Stream with error handling
     */
    public Flux<String> streamWithErrorHandling(String message) {
        log.info("Starting stream with error handling");
        
        return chatClient.prompt()
            .user(message)
            .stream()
            .content()
            .doOnNext(chunk -> log.debug("Received chunk: {} chars", chunk.length()))
            .doOnError(error -> log.error("Stream error occurred", error))
            .doOnComplete(() -> log.info("Stream completed successfully"))
            .onErrorResume(error -> {
                log.error("Handling stream error", error);
                return Flux.just("Sorry, an error occurred while processing your request.");
            });
    }
    
    /**
     * Stream with progress indicators
     */
    public Flux<String> streamWithProgress(String message) {
        log.info("Starting stream with progress");
        
        return Flux.concat(
            Flux.just("[Processing your request...]\n\n"),
            chatClient.prompt()
                .user(message)
                .stream()
                .content(),
            Flux.just("\n\n[Response complete]")
        );
    }
    
    /**
     * Stream story with chunks
     */
    public Flux<String> streamStory(String topic) {
        log.info("Streaming creative story about: {}", topic);
        
        String prompt = String.format("""
            Write a creative short story about %s.
            Make it engaging and entertaining.
            Structure it with a beginning, middle, and end.
            Keep it to about 300 words.
            """, topic);
        
        return chatClient.prompt()
            .user(prompt)
            .stream()
            .content();
    }
    
    /**
     * Stream code generation
     */
    public Flux<String> streamCodeGeneration(String requirement) {
        log.info("Streaming code generation for: {}", requirement);
        
        String prompt = String.format("""
            Generate Java code for: %s
            
            Include:
            1. Necessary imports
            2. Proper documentation
            3. Error handling
            4. Example usage
            
            Make it production-ready and follow best practices.
            """, requirement);
        
        return chatClient.prompt()
            .user(prompt)
            .stream()
            .content();
    }
    
    /**
     * Stream with timeout
     */
    public Flux<String> streamWithTimeout(String message, int timeoutSeconds) {
        log.info("Starting stream with {}s timeout", timeoutSeconds);
        
        return chatClient.prompt()
            .user(message)
            .stream()
            .content()
            .timeout(Duration.ofSeconds(timeoutSeconds))
            .onErrorResume(error -> {
                if (error instanceof java.util.concurrent.TimeoutException) {
                    log.warn("Stream timed out after {}s", timeoutSeconds);
                    return Flux.just("\n\n[Request timed out - response may be incomplete]");
                }
                log.error("Stream error", error);
                return Flux.just("\n\n[An error occurred]");
            });
    }
    
    /**
     * Buffered streaming - accumulates chunks before emitting
     */
    public Flux<String> streamBuffered(String message, int bufferSize) {
        log.info("Starting buffered stream with buffer size: {}", bufferSize);
        
        return chatClient.prompt()
            .user(message)
            .stream()
            .content()
            .buffer(bufferSize)
            .map(chunks -> String.join("", chunks));
    }
    
    /**
     * Stream multiple responses (e.g., for batch processing)
     */
    public Flux<String> streamMultipleResponses(String[] questions) {
        log.info("Streaming responses for {} questions", questions.length);
        
        return Flux.fromArray(questions)
            .flatMap(question -> 
                Flux.concat(
                    Flux.just(String.format("\n\n=== Question: %s ===\n", question)),
                    chatClient.prompt()
                        .user(question)
                        .stream()
                        .content(),
                    Flux.just("\n" + "=".repeat(50))
                )
            );
    }
    
    /**
     * Stream with rate limiting
     */
    public Flux<String> streamWithRateLimit(String message, Duration delayBetweenChunks) {
        log.info("Starting rate-limited stream");
        
        return chatClient.prompt()
            .user(message)
            .stream()
            .content()
            .delayElements(delayBetweenChunks);
    }
    
    /**
     * Stream with custom formatting
     */
    public Flux<String> streamFormatted(String message) {
        log.info("Starting formatted stream");
        
        return chatClient.prompt()
            .user(message)
            .stream()
            .content()
            .map(chunk -> {
                // Add custom formatting to each chunk
                // For example, converting markdown code blocks to HTML
                return chunk.replace("```", "\n<code>\n")
                           .replace("```", "\n</code>\n");
            });
    }
    
    /**
     * Collect streaming response into complete string
     * Useful when you need the full response but want to use streaming internally
     */
    public String collectStream(String message) {
        log.info("Collecting stream into complete response");
        
        return chatClient.prompt()
            .user(message)
            .stream()
            .content()
            .collectList()
            .map(chunks -> String.join("", chunks))
            .block(); // Block to get the final result
    }
}
