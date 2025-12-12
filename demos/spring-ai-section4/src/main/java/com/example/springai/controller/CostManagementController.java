package com.example.springai.controller;

import com.example.springai.service.CachedAiService;
import com.example.springai.service.CostTrackingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller for cost management and optimization
 */
@RestController
@RequestMapping("/api/cost")
@Slf4j
public class CostManagementController {
    
    private final CostTrackingService costTrackingService;
    private final CachedAiService cachedAiService;
    
    public CostManagementController(CostTrackingService costTrackingService,
                                   CachedAiService cachedAiService) {
        this.costTrackingService = costTrackingService;
        this.cachedAiService = cachedAiService;
    }
    
    /**
     * Query with cost tracking
     * POST /api/cost/tracked-query
     * Body: {"question": "What is AI?"}
     */
    @PostMapping("/tracked-query")
    public CostTrackingService.QueryResult trackedQuery(@RequestBody Map<String, String> request) {
        String question = request.get("question");
        log.info("Cost-tracked query: {}", question);
        
        return costTrackingService.queryWithTracking(question);
    }
    
    /**
     * Get cumulative cost statistics
     * GET /api/cost/statistics
     */
    @GetMapping("/statistics")
    public CostTrackingService.CostStatistics getStatistics() {
        return costTrackingService.getStatistics();
    }
    
    /**
     * Reset cost statistics
     * POST /api/cost/reset
     */
    @PostMapping("/reset")
    public Map<String, String> resetStatistics() {
        costTrackingService.resetStatistics();
        return Map.of("message", "Cost statistics reset successfully");
    }
    
    /**
     * Cached query (reduces API calls and costs)
     * POST /api/cost/cached-query
     * Body: {"question": "What is AI?"}
     */
    @PostMapping("/cached-query")
    public CachedAiService.CachedResponse cachedQuery(@RequestBody Map<String, String> request) {
        String question = request.get("question");
        log.info("Cached query: {}", question);
        
        return cachedAiService.manualCachedQuery(question);
    }
    
    /**
     * Get cache statistics
     * GET /api/cost/cache-stats
     */
    @GetMapping("/cache-stats")
    public CachedAiService.CacheStats getCacheStats() {
        return cachedAiService.getCacheStats();
    }
    
    /**
     * Clear response cache
     * POST /api/cost/clear-cache
     */
    @PostMapping("/clear-cache")
    public Map<String, String> clearCache() {
        cachedAiService.clearCache();
        return Map.of("message", "Cache cleared successfully");
    }
    
    /**
     * Compare costs: with and without caching
     * POST /api/cost/compare-caching
     * Body: {"question": "What is AI?"}
     */
    @PostMapping("/compare-caching")
    public Map<String, Object> compareCaching(@RequestBody Map<String, String> request) {
        String question = request.get("question");
        
        // First call (without cache)
        long startNonCached = System.currentTimeMillis();
        var nonCachedResult = costTrackingService.queryWithTracking(question);
        long nonCachedDuration = System.currentTimeMillis() - startNonCached;
        
        // Second call (with cache)
        long startCached = System.currentTimeMillis();
        var cachedResult = cachedAiService.manualCachedQuery(question);
        long cachedDuration = System.currentTimeMillis() - startCached;
        
        // Third call (should be from cache)
        long startCached2 = System.currentTimeMillis();
        var cachedResult2 = cachedAiService.manualCachedQuery(question);
        long cachedDuration2 = System.currentTimeMillis() - startCached2;
        
        return Map.of(
            "question", question,
            "nonCached", Map.of(
                "duration", nonCachedDuration + "ms",
                "cost", String.format("$%.4f", nonCachedResult.cost()),
                "tokens", nonCachedResult.totalTokens()
            ),
            "firstCachedCall", Map.of(
                "duration", cachedDuration + "ms",
                "fromCache", cachedResult.fromCache(),
                "cost", cachedResult.fromCache() ? "$0.0000" : "~$" + String.format("%.4f", nonCachedResult.cost())
            ),
            "secondCachedCall", Map.of(
                "duration", cachedDuration2 + "ms",
                "fromCache", cachedResult2.fromCache(),
                "cost", "$0.0000 (from cache)"
            ),
            "savings", Map.of(
                "message", "Second cached call saved 100% of API costs",
                "timeReduction", String.format("%.1f%%", 
                    ((nonCachedDuration - cachedDuration2) / (double) nonCachedDuration) * 100)
            )
        );
    }
}
