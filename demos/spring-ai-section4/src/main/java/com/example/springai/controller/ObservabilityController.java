package com.example.springai.controller;

import com.example.springai.service.ObservableAiService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller for observability and monitoring
 */
@RestController
@RequestMapping("/api/observability")
@Slf4j
public class ObservabilityController {
    
    private final ObservableAiService observableAiService;
    
    public ObservabilityController(ObservableAiService observableAiService) {
        this.observableAiService = observableAiService;
    }
    
    /**
     * Query with full observability (logging, metrics, tracing)
     * POST /api/observability/query
     * Body: {"question": "What is AI?"}
     */
    @PostMapping("/query")
    public Map<String, String> observableQuery(@RequestBody Map<String, String> request) {
        String question = request.get("question");
        log.info("Observable query received: {}", question);
        
        String answer = observableAiService.observableQuery(question);
        
        return Map.of(
            "question", question,
            "answer", answer
        );
    }
    
    /**
     * Get current metrics snapshot
     * GET /api/observability/metrics
     */
    @GetMapping("/metrics")
    public ObservableAiService.MetricsSnapshot getMetrics() {
        return observableAiService.getMetrics();
    }
    
    /**
     * Health check endpoint
     * GET /api/observability/health
     */
    @GetMapping("/health")
    public Map<String, Object> health() {
        var metrics = observableAiService.getMetrics();
        
        String status = metrics.successRate() >= 95 ? "healthy" : 
                       metrics.successRate() >= 80 ? "degraded" : "unhealthy";
        
        return Map.of(
            "status", status,
            "successRate", String.format("%.2f%%", metrics.successRate()),
            "activeRequests", metrics.activeRequests(),
            "avgResponseTime", String.format("%.2fms", metrics.avgResponseTimeMs())
        );
    }
}
