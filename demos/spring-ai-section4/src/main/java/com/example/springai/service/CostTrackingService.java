package com.example.springai.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Service for tracking AI costs and token usage
 */
@Service
@Slf4j
public class CostTrackingService {
    
    private final ChatModel chatModel;
    
    // Cumulative statistics
    private final AtomicInteger totalRequests = new AtomicInteger(0);
    private final AtomicLong totalPromptTokens = new AtomicLong(0);
    private final AtomicLong totalCompletionTokens = new AtomicLong(0);
    private final AtomicLong totalTokens = new AtomicLong(0);
    
    // Cost rates (per 1K tokens) - GPT-4 pricing
    private static final double PROMPT_COST_PER_1K = 0.03;
    private static final double COMPLETION_COST_PER_1K = 0.06;
    
    public CostTrackingService(ChatModel chatModel) {
        this.chatModel = chatModel;
    }
    
    /**
     * Query with full cost tracking
     */
    public QueryResult queryWithTracking(String question) {
        long startTime = System.currentTimeMillis();
        
        // Create prompt
        Prompt prompt = new Prompt(new UserMessage(question));
        
        // Call model
        ChatResponse response = chatModel.call(prompt);
        
        long duration = System.currentTimeMillis() - startTime;
        
        // Extract token usage
        var usage = response.getMetadata().getUsage();
        int promptTokens = usage.getPromptTokens();
        int completionTokens = usage.getGenerationTokens();
        int total = usage.getTotalTokens();
        
        // Calculate costs
        double promptCost = (promptTokens / 1000.0) * PROMPT_COST_PER_1K;
        double completionCost = (completionTokens / 1000.0) * COMPLETION_COST_PER_1K;
        double totalCost = promptCost + completionCost;
        
        // Update cumulative statistics
        totalRequests.incrementAndGet();
        totalPromptTokens.addAndGet(promptTokens);
        totalCompletionTokens.addAndGet(completionTokens);
        totalTokens.addAndGet(total);
        
        // Log details
        log.info("Request cost: ${} | Prompt: {} tokens (${}) | Completion: {} tokens (${}) | Total: {} tokens | Duration: {}ms",
            String.format("%.4f", totalCost),
            promptTokens, String.format("%.4f", promptCost),
            completionTokens, String.format("%.4f", completionCost),
            total, duration);
        
        String content = response.getResult().getOutput().getContent();
        
        return new QueryResult(
            question,
            content,
            promptTokens,
            completionTokens,
            total,
            totalCost,
            duration
        );
    }
    
    /**
     * Get cumulative statistics
     */
    public CostStatistics getStatistics() {
        int requests = totalRequests.get();
        long promptToks = totalPromptTokens.get();
        long completionToks = totalCompletionTokens.get();
        long totalToks = totalTokens.get();
        
        double totalCost = (promptToks / 1000.0) * PROMPT_COST_PER_1K +
                          (completionToks / 1000.0) * COMPLETION_COST_PER_1K;
        
        double avgTokensPerRequest = requests > 0 ? (double) totalToks / requests : 0;
        double avgCostPerRequest = requests > 0 ? totalCost / requests : 0;
        
        return new CostStatistics(
            requests,
            promptToks,
            completionToks,
            totalToks,
            totalCost,
            avgTokensPerRequest,
            avgCostPerRequest
        );
    }
    
    /**
     * Reset statistics (for testing)
     */
    public void resetStatistics() {
        totalRequests.set(0);
        totalPromptTokens.set(0);
        totalCompletionTokens.set(0);
        totalTokens.set(0);
        log.info("Cost statistics reset");
    }
    
    public record QueryResult(
        String question,
        String answer,
        int promptTokens,
        int completionTokens,
        int totalTokens,
        double cost,
        long durationMs
    ) {}
    
    public record CostStatistics(
        int totalRequests,
        long totalPromptTokens,
        long totalCompletionTokens,
        long totalTokens,
        double totalCost,
        double avgTokensPerRequest,
        double avgCostPerRequest
    ) {}
}
