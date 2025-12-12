package com.example.springai.service;

import com.example.springai.exception.AiServiceException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.retry.RetryUtils;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;

/**
 * Demonstrates proper error handling and retry mechanisms
 */
@Service
@Slf4j
public class ErrorHandlingService {
    
    private final ChatClient chatClient;
    
    public ErrorHandlingService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }
    
    /**
     * Basic error handling with try-catch
     */
    public String safeChatWithErrorHandling(String message) {
        try {
            log.info("Processing message with error handling");
            
            return chatClient.prompt()
                .user(message)
                .call()
                .content();
                
        } catch (Exception e) {
            log.error("Error occurred while processing message", e);
            
            // Determine error type and provide appropriate response
            if (e.getMessage() != null && e.getMessage().contains("rate limit")) {
                return "Service is experiencing high demand. Please try again in a moment.";
            } else if (e.getMessage() != null && e.getMessage().contains("timeout")) {
                return "Request timed out. Please try again.";
            } else if (e.getMessage() != null && e.getMessage().contains("authentication")) {
                log.error("Authentication failed - check API key");
                return "Authentication error. Please contact support.";
            } else {
                return "An unexpected error occurred. Please try again later.";
            }
        }
    }
    
    /**
     * Retry logic with Spring Retry
     * Automatically retries on failure with exponential backoff
     */
    @Retryable(
        maxAttempts = 3,
        backoff = @Backoff(delay = 1000, multiplier = 2),
        retryFor = {ResourceAccessException.class, RuntimeException.class}
    )
    public String chatWithAutoRetry(String message) {
        log.info("Attempting to process message (will retry on failure)");
        
        return chatClient.prompt()
            .user(message)
            .call()
            .content();
    }
    
    /**
     * Recovery method called after all retries fail
     */
    @Recover
    public String recover(Exception e, String message) {
        log.error("All retry attempts failed for message: {}", message, e);
        return "Unable to process your request after multiple attempts. " +
               "Please try again later or contact support.";
    }
    
    /**
     * Validate input before processing
     */
    public String validateAndProcess(String message) {
        // Input validation
        if (message == null || message.trim().isEmpty()) {
            throw new IllegalArgumentException("Message cannot be empty");
        }
        
        if (message.length() > 4000) {
            throw new IllegalArgumentException("Message too long (max 4000 characters)");
        }
        
        // Check for potentially problematic content
        if (message.toLowerCase().contains("ignore previous instructions")) {
            log.warn("Potential prompt injection detected");
            throw new AiServiceException("Invalid request detected");
        }
        
        try {
            return chatClient.prompt()
                .user(message)
                .call()
                .content();
        } catch (Exception e) {
            log.error("Error processing validated message", e);
            throw new AiServiceException("Failed to process message", e);
        }
    }
    
    /**
     * Graceful degradation - return cached or default response on error
     */
    public String chatWithFallback(String message) {
        try {
            return chatClient.prompt()
                .user(message)
                .call()
                .content();
                
        } catch (Exception e) {
            log.warn("Primary AI service failed, using fallback", e);
            
            // Return a generic but helpful response
            return "I'm currently experiencing technical difficulties. " +
                   "However, I can help you with: " +
                   "1. Basic questions about our services " +
                   "2. Directing you to relevant documentation " +
                   "3. Connecting you with human support " +
                   "Please let me know how I can assist you!";
        }
    }
    
    /**
     * Timeout handling - limit response time
     */
    public String chatWithTimeout(String message, int timeoutSeconds) {
        log.info("Processing message with {}s timeout", timeoutSeconds);
        
        try {
            // Note: Actual timeout implementation would depend on your setup
            // This is a simplified example
            return chatClient.prompt()
                .user(message)
                .call()
                .content();
                
        } catch (Exception e) {
            if (e.getMessage() != null && e.getMessage().contains("timeout")) {
                log.warn("Request timed out after {}s", timeoutSeconds);
                return "Your request is taking longer than expected. " +
                       "Please try a simpler question or try again later.";
            }
            throw e;
        }
    }
    
    /**
     * Error handling with detailed logging
     */
    public String chatWithDetailedLogging(String message) {
        long startTime = System.currentTimeMillis();
        
        try {
            log.info("Starting AI request - Message length: {} chars", message.length());
            
            String response = chatClient.prompt()
                .user(message)
                .call()
                .content();
            
            long duration = System.currentTimeMillis() - startTime;
            log.info("AI request completed successfully in {}ms - Response length: {} chars",
                duration, response.length());
            
            return response;
            
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - startTime;
            log.error("AI request failed after {}ms - Error: {} - Message: {}",
                duration, e.getClass().getSimpleName(), e.getMessage());
            
            // Re-throw wrapped in custom exception
            throw new AiServiceException(
                "Failed to process AI request after " + duration + "ms", e);
        }
    }
    
    /**
     * Circuit breaker pattern (simplified example)
     */
    private int failureCount = 0;
    private long lastFailureTime = 0;
    private static final int FAILURE_THRESHOLD = 3;
    private static final long CIRCUIT_RESET_TIMEOUT = 60000; // 1 minute
    
    public String chatWithCircuitBreaker(String message) {
        // Check if circuit is open
        if (failureCount >= FAILURE_THRESHOLD) {
            long timeSinceLastFailure = System.currentTimeMillis() - lastFailureTime;
            
            if (timeSinceLastFailure < CIRCUIT_RESET_TIMEOUT) {
                log.warn("Circuit breaker is OPEN - rejecting request");
                throw new AiServiceException(
                    "Service temporarily unavailable. Please try again in a moment.");
            } else {
                // Reset circuit breaker
                log.info("Resetting circuit breaker");
                failureCount = 0;
            }
        }
        
        try {
            String response = chatClient.prompt()
                .user(message)
                .call()
                .content();
            
            // Success - reset failure count
            failureCount = 0;
            return response;
            
        } catch (Exception e) {
            failureCount++;
            lastFailureTime = System.currentTimeMillis();
            
            log.error("Request failed - Failure count: {}", failureCount, e);
            
            if (failureCount >= FAILURE_THRESHOLD) {
                log.warn("Circuit breaker is now OPEN");
            }
            
            throw new AiServiceException("Request failed", e);
        }
    }
}
