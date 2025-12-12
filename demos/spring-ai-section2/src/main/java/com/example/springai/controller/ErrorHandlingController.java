package com.example.springai.controller;

import com.example.springai.service.ErrorHandlingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller demonstrating error handling
 */
@RestController
@RequestMapping("/api/error-handling")
@Slf4j
public class ErrorHandlingController {
    
    private final ErrorHandlingService errorHandlingService;
    
    public ErrorHandlingController(ErrorHandlingService errorHandlingService) {
        this.errorHandlingService = errorHandlingService;
    }
    
    /**
     * Safe chat with error handling
     * Example: POST /api/error-handling/safe-chat
     * Body: {"message": "Hello"}
     */
    @PostMapping("/safe-chat")
    public Map<String, String> safeChat(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        String response = errorHandlingService.safeChatWithErrorHandling(message);
        
        return Map.of(
            "message", message,
            "response", response
        );
    }
    
    /**
     * Chat with automatic retry
     * Example: POST /api/error-handling/retry-chat
     * Body: {"message": "Hello"}
     */
    @PostMapping("/retry-chat")
    public Map<String, String> retryChat(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        String response = errorHandlingService.chatWithAutoRetry(message);
        
        return Map.of(
            "message", message,
            "response", response,
            "info", "This endpoint uses automatic retry with exponential backoff"
        );
    }
    
    /**
     * Chat with input validation
     * Example: POST /api/error-handling/validated-chat
     * Body: {"message": "Hello"}
     */
    @PostMapping("/validated-chat")
    public ResponseEntity<?> validatedChat(@RequestBody Map<String, String> request) {
        try {
            String message = request.get("message");
            String response = errorHandlingService.validateAndProcess(message);
            
            return ResponseEntity.ok(Map.of(
                "message", message,
                "response", response
            ));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Validation failed",
                "message", e.getMessage()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                "error", "Processing failed",
                "message", e.getMessage()
            ));
        }
    }
    
    /**
     * Chat with fallback
     * Example: POST /api/error-handling/fallback-chat
     * Body: {"message": "Hello"}
     */
    @PostMapping("/fallback-chat")
    public Map<String, String> fallbackChat(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        String response = errorHandlingService.chatWithFallback(message);
        
        return Map.of(
            "message", message,
            "response", response,
            "info", "This endpoint provides fallback responses on error"
        );
    }
    
    /**
     * Chat with timeout
     * Example: POST /api/error-handling/timeout-chat
     * Body: {"message": "Hello", "timeoutSeconds": 10}
     */
    @PostMapping("/timeout-chat")
    public Map<String, Object> timeoutChat(@RequestBody Map<String, Object> request) {
        String message = (String) request.get("message");
        int timeout = request.containsKey("timeoutSeconds") 
            ? Integer.parseInt(request.get("timeoutSeconds").toString())
            : 30;
        
        String response = errorHandlingService.chatWithTimeout(message, timeout);
        
        return Map.of(
            "message", message,
            "response", response,
            "timeoutSeconds", timeout
        );
    }
    
    /**
     * Chat with detailed logging
     * Example: POST /api/error-handling/logged-chat
     * Body: {"message": "Hello"}
     */
    @PostMapping("/logged-chat")
    public Map<String, String> loggedChat(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        String response = errorHandlingService.chatWithDetailedLogging(message);
        
        return Map.of(
            "message", message,
            "response", response,
            "info", "Check application logs for detailed timing and metrics"
        );
    }
    
    /**
     * Chat with circuit breaker
     * Example: POST /api/error-handling/circuit-breaker-chat
     * Body: {"message": "Hello"}
     */
    @PostMapping("/circuit-breaker-chat")
    public ResponseEntity<?> circuitBreakerChat(@RequestBody Map<String, String> request) {
        try {
            String message = request.get("message");
            String response = errorHandlingService.chatWithCircuitBreaker(message);
            
            return ResponseEntity.ok(Map.of(
                "message", message,
                "response", response
            ));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "error", "Circuit breaker triggered",
                "message", e.getMessage(),
                "info", "Service will be available again shortly"
            ));
        }
    }
    
    /**
     * Global exception handler
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleException(Exception e) {
        log.error("Unhandled exception in controller", e);
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
            "error", "An unexpected error occurred",
            "message", e.getMessage(),
            "type", e.getClass().getSimpleName()
        ));
    }
}
