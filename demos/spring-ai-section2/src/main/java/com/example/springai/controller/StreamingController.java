package com.example.springai.controller;

import com.example.springai.service.StreamingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.time.Duration;
import java.util.Map;

/**
 * Controller demonstrating streaming responses
 */
@RestController
@RequestMapping("/api/streaming")
@Slf4j
public class StreamingController {
    
    private final StreamingService streamingService;
    
    public StreamingController(StreamingService streamingService) {
        this.streamingService = streamingService;
    }
    
    /**
     * Basic streaming response
     * Example: GET /api/streaming/stream?message=Write a story
     * Use curl -N to see real-time streaming
     */
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@RequestParam String message) {
        log.info("Starting stream");
        return streamingService.streamResponse(message);
    }
    
    /**
     * Stream with error handling
     * Example: GET /api/streaming/stream-safe?message=Write a story
     */
    @GetMapping(value = "/stream-safe", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamSafe(@RequestParam String message) {
        log.info("Starting safe stream");
        return streamingService.streamWithErrorHandling(message);
    }
    
    /**
     * Stream with progress indicators
     * Example: GET /api/streaming/stream-progress?message=Explain quantum computing
     */
    @GetMapping(value = "/stream-progress", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamWithProgress(@RequestParam String message) {
        log.info("Starting stream with progress");
        return streamingService.streamWithProgress(message);
    }
    
    /**
     * Stream a creative story
     * Example: GET /api/streaming/stream-story?topic=robots
     */
    @GetMapping(value = "/stream-story", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamStory(@RequestParam String topic) {
        log.info("Streaming story about: {}", topic);
        return streamingService.streamStory(topic);
    }
    
    /**
     * Stream code generation
     * Example: GET /api/streaming/stream-code?requirement=binary search algorithm
     */
    @GetMapping(value = "/stream-code", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamCode(@RequestParam String requirement) {
        log.info("Streaming code generation");
        return streamingService.streamCodeGeneration(requirement);
    }
    
    /**
     * Stream with timeout
     * Example: GET /api/streaming/stream-timeout?message=Hello&timeoutSeconds=10
     */
    @GetMapping(value = "/stream-timeout", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamWithTimeout(
            @RequestParam String message,
            @RequestParam(defaultValue = "30") int timeoutSeconds) {
        
        log.info("Starting stream with timeout: {}s", timeoutSeconds);
        return streamingService.streamWithTimeout(message, timeoutSeconds);
    }
    
    /**
     * Buffered streaming
     * Example: GET /api/streaming/stream-buffered?message=Hello&bufferSize=5
     */
    @GetMapping(value = "/stream-buffered", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamBuffered(
            @RequestParam String message,
            @RequestParam(defaultValue = "3") int bufferSize) {
        
        log.info("Starting buffered stream with buffer size: {}", bufferSize);
        return streamingService.streamBuffered(message, bufferSize);
    }
    
    /**
     * Stream multiple responses
     * Example: POST /api/streaming/stream-batch
     * Body: {"questions": ["What is Java?", "What is Python?", "What is JavaScript?"]}
     */
    @PostMapping(value = "/stream-batch", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamBatch(@RequestBody Map<String, String[]> request) {
        String[] questions = request.get("questions");
        log.info("Streaming {} responses", questions.length);
        return streamingService.streamMultipleResponses(questions);
    }
    
    /**
     * Rate-limited streaming
     * Example: GET /api/streaming/stream-rate-limited?message=Hello&delayMs=100
     */
    @GetMapping(value = "/stream-rate-limited", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> streamRateLimited(
            @RequestParam String message,
            @RequestParam(defaultValue = "50") long delayMs) {
        
        log.info("Starting rate-limited stream with {}ms delay", delayMs);
        return streamingService.streamWithRateLimit(message, Duration.ofMillis(delayMs));
    }
    
    /**
     * Collect stream into complete response (non-streaming endpoint for comparison)
     * Example: POST /api/streaming/collect
     * Body: {"message": "Hello"}
     */
    @PostMapping("/collect")
    public Map<String, String> collectStream(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        log.info("Collecting stream into complete response");
        
        long startTime = System.currentTimeMillis();
        String response = streamingService.collectStream(message);
        long duration = System.currentTimeMillis() - startTime;
        
        return Map.of(
            "message", message,
            "response", response,
            "durationMs", String.valueOf(duration),
            "info", "This collects the entire stream before returning"
        );
    }
}
