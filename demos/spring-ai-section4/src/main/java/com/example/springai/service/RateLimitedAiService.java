package com.example.springai.service;

import com.example.springai.exception.RateLimitException;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterConfig;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Rate-limited AI service to prevent abuse
 */
@Service
@Slf4j
public class RateLimitedAiService {
    
    private final ChatClient chatClient;
    private final Map<String, RateLimiter> rateLimiters = new ConcurrentHashMap<>();
    private final RateLimiterRegistry rateLimiterRegistry;
    
    public RateLimitedAiService(ChatClient chatClient) {
        this.chatClient = chatClient;
        
        // Configure rate limiter: 10 requests per minute
        RateLimiterConfig config = RateLimiterConfig.custom()
            .limitRefreshPeriod(Duration.ofMinutes(1))
            .limitForPeriod(10)
            .timeoutDuration(Duration.ofMillis(100))
            .build();
        
        this.rateLimiterRegistry = RateLimiterRegistry.of(config);
    }
    
    /**
     * Query with rate limiting per user
     */
    public String query(String userId, String question) {
        log.debug("Rate-limited query from user: {}", userId);
        
        // Get or create rate limiter for user
        RateLimiter rateLimiter = rateLimiters.computeIfAbsent(
            userId,
            id -> rateLimiterRegistry.rateLimiter(id)
        );
        
        // Check rate limit
        boolean allowed = rateLimiter.acquirePermission();
        
        if (!allowed) {
            int availablePermissions = rateLimiter.getMetrics()
                .getAvailablePermissions();
            
            log.warn("Rate limit exceeded for user: {}", userId);
            throw new RateLimitException(
                "Rate limit exceeded. Available requests: " + availablePermissions +
                ". Try again in a minute."
            );
        }
        
        // Process query
        try {
            String response = chatClient.prompt()
                .user(question)
                .call()
                .content();
            
            log.info("Rate-limited query processed for user: {}", userId);
            return response;
            
        } catch (Exception e) {
            log.error("Error processing rate-limited query", e);
            throw e;
        }
    }
    
    /**
     * Get rate limit statistics for a user
     */
    public RateLimitStats getStats(String userId) {
        RateLimiter rateLimiter = rateLimiters.get(userId);
        
        if (rateLimiter == null) {
            return new RateLimitStats(10, 10, 0);
        }
        
        var metrics = rateLimiter.getMetrics();
        return new RateLimitStats(
            10, // limit
            metrics.getAvailablePermissions(),
            metrics.getNumberOfWaitingThreads()
        );
    }
    
    public record RateLimitStats(
        int limit,
        int available,
        int waiting
    ) {}
}
