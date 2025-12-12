package com.example.springai.controller;

import com.example.springai.service.ComparisonService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller demonstrating ChatClient vs ChatModel
 */
@RestController
@RequestMapping("/api/comparison")
@Slf4j
public class ComparisonController {
    
    private final ComparisonService comparisonService;
    
    public ComparisonController(ComparisonService comparisonService) {
        this.comparisonService = comparisonService;
    }
    
    /**
     * Compare both approaches
     */
    @PostMapping("/compare")
    public Map<String, Object> compare(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        log.info("Comparing ChatModel vs ChatClient for message");
        
        long startModel = System.currentTimeMillis();
        String modelResponse = comparisonService.usingChatModel(message);
        long modelTime = System.currentTimeMillis() - startModel;
        
        long startClient = System.currentTimeMillis();
        String clientResponse = comparisonService.usingChatClient(message);
        long clientTime = System.currentTimeMillis() - startClient;
        
        return Map.of(
            "message", message,
            "chatModel", Map.of(
                "response", modelResponse,
                "timeMs", modelTime,
                "approach", "Low-level (more control, more boilerplate)"
            ),
            "chatClient", Map.of(
                "response", clientResponse,
                "timeMs", clientTime,
                "approach", "High-level (cleaner, recommended)"
            ),
            "recommendation", "Use ChatClient for most cases - cleaner and more maintainable"
        );
    }
    
    /**
     * Get full response with metadata
     */
    @PostMapping("/full-response")
    public Map<String, Object> getFullResponse(@RequestBody Map<String, String> request) {
        String message = request.get("message");
        log.info("Getting full ChatResponse with metadata");
        
        ChatResponse response = comparisonService.getFullResponse(message);
        
        return Map.of(
            "content", response.getResult().getOutput().getContent(),
            "model", response.getMetadata().getModel(),
            "finishReason", response.getResult().getMetadata().getFinishReason(),
            "usage", Map.of(
                "promptTokens", response.getMetadata().getUsage().getPromptTokens(),
                "completionTokens", response.getMetadata().getUsage().getGenerationTokens(),
                "totalTokens", response.getMetadata().getUsage().getTotalTokens()
            )
        );
    }
}
