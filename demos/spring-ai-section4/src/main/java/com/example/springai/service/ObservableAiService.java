package com.example.springai.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Observability service with comprehensive metrics
 */
@Service
@Slf4j
public class ObservableAiService {
    
    private final ChatClient chatClient;
    private final MeterRegistry meterRegistry;
    
    // Metrics
    private final Counter requestCounter;
    private final Counter successCounter;
    private final Counter errorCounter;
    private final Timer responseTimer;
    private final AtomicInteger activeRequests;
    
    public ObservableAiService(ChatClient chatClient, MeterRegistry meterRegistry) {
        this.chatClient = chatClient;
        this.meterRegistry = meterRegistry;
        
        // Initialize metrics
        this.requestCounter = Counter.builder("ai.requests.total")
            .description("Total number of AI requests")
            .tag("service", "ai")
            .register(meterRegistry);
        
        this.successCounter = Counter.builder("ai.requests.success")
            .description("Successful AI requests")
            .tag("service", "ai")
            .register(meterRegistry);
        
        this.errorCounter = Counter.builder("ai.requests.error")
            .description("Failed AI requests")
            .tag("service", "ai")
            .register(meterRegistry);
        
        this.responseTimer = Timer.builder("ai.response.time")
            .description("AI response time")
            .tag("service", "ai")
            .register(meterRegistry);
        
        this.activeRequests = meterRegistry.gauge("ai.active.requests",
            new AtomicInteger(0));
    }
    
    /**
     * Query with full observability
     */
    public String observableQuery(String question) {
        String requestId = java.util.UUID.randomUUID().toString();
        
        // Log request
        log.info("AI Request [{}] - Question: {}", requestId, question);
        
        // Increment metrics
        requestCounter.increment();
        activeRequests.incrementAndGet();
        
        try {
            // Time the request
            String response = responseTimer.record(() -> {
                return chatClient.prompt()
                    .user(question)
                    .call()
                    .content();
            });
            
            // Log success
            log.info("AI Response [{}] - Length: {} chars", requestId, response.length());
            successCounter.increment();
            
            return response;
            
        } catch (Exception e) {
            // Log error
            log.error("AI Error [{}] - Error: {}", requestId, e.getMessage(), e);
            errorCounter.increment();
            
            // Record error metric
            meterRegistry.counter("ai.errors.by.type",
                "type", e.getClass().getSimpleName()).increment();
            
            throw e;
            
        } finally {
            activeRequests.decrementAndGet();
        }
    }
    
    /**
     * Get current metrics snapshot
     */
    public MetricsSnapshot getMetrics() {
        return new MetricsSnapshot(
            (long) requestCounter.count(),
            (long) successCounter.count(),
            (long) errorCounter.count(),
            activeRequests.get(),
            responseTimer.count(),
            responseTimer.mean(),
            responseTimer.max(),
            calculateSuccessRate()
        );
    }
    
    private double calculateSuccessRate() {
        long total = (long) requestCounter.count();
        if (total == 0) return 0.0;
        
        long success = (long) successCounter.count();
        return (success / (double) total) * 100;
    }
    
    public record MetricsSnapshot(
        long totalRequests,
        long successfulRequests,
        long failedRequests,
        int activeRequests,
        long timedRequests,
        double avgResponseTimeMs,
        double maxResponseTimeMs,
        double successRate
    ) {}
}
