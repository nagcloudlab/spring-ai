package com.example.springai.controller;

import com.example.springai.model.RagResponse;
import com.example.springai.service.RagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller for RAG (Retrieval Augmented Generation) queries
 */
@RestController
@RequestMapping("/api/rag")
@Slf4j
public class RagController {
    
    private final RagService ragService;
    
    public RagController(RagService ragService) {
        this.ragService = ragService;
    }
    
    /**
     * Simple RAG query - returns answer only
     * POST /api/rag/ask
     * Body: {"question": "What is the vacation policy?"}
     */
    @PostMapping("/ask")
    public ResponseEntity<Map<String, String>> ask(@RequestBody Map<String, String> request) {
        String question = request.get("question");
        log.info("RAG query: {}", question);
        
        String answer = ragService.ask(question);
        
        Map<String, String> response = new HashMap<>();
        response.put("question", question);
        response.put("answer", answer);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * RAG query with sources
     * POST /api/rag/ask-with-sources
     * Body: {
     *   "question": "What is the vacation policy?",
     *   "topK": 3,
     *   "similarityThreshold": 0.7
     * }
     */
    @PostMapping("/ask-with-sources")
    public ResponseEntity<RagResponse> askWithSources(@RequestBody Map<String, Object> request) {
        String question = (String) request.get("question");
        int topK = (int) request.getOrDefault("topK", 3);
        double threshold = (double) request.getOrDefault("similarityThreshold", 0.7);
        
        log.info("RAG query with sources: {} (topK={}, threshold={})", question, topK, threshold);
        
        RagResponse response = ragService.askWithSources(question, topK, threshold);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * RAG query with metadata filtering
     * POST /api/rag/ask-filtered
     * Body: {
     *   "question": "What is the vacation policy?",
     *   "filter": "category == 'HR'",
     *   "topK": 3
     * }
     */
    @PostMapping("/ask-filtered")
    public ResponseEntity<RagResponse> askFiltered(@RequestBody Map<String, Object> request) {
        String question = (String) request.get("question");
        String filter = (String) request.getOrDefault("filter", "");
        int topK = (int) request.getOrDefault("topK", 3);
        
        log.info("RAG query with filter: {} (filter: {})", question, filter);
        
        RagResponse response = ragService.askWithFilter(question, filter, topK);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Semantic search - find similar documents without generating answer
     * POST /api/rag/search
     * Body: {
     *   "query": "vacation time off",
     *   "topK": 5,
     *   "threshold": 0.6
     * }
     */
    @PostMapping("/search")
    public ResponseEntity<Map<String, Object>> semanticSearch(@RequestBody Map<String, Object> request) {
        String query = (String) request.get("query");
        int topK = (int) request.getOrDefault("topK", 5);
        double threshold = (double) request.getOrDefault("threshold", 0.6);
        
        log.info("Semantic search: {} (topK={}, threshold={})", query, topK, threshold);
        
        List<Document> documents = ragService.semanticSearch(query, topK, threshold);
        
        // Convert documents to response format
        List<Map<String, Object>> results = documents.stream()
            .map(doc -> {
                Map<String, Object> result = new HashMap<>();
                result.put("content", doc.getContent());
                result.put("metadata", doc.getMetadata());
                return result;
            })
            .collect(Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("query", query);
        response.put("totalResults", results.size());
        response.put("results", results);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Multi-query RAG - ask multiple related questions
     * POST /api/rag/multi-ask
     * Body: {
     *   "questions": [
     *     "What is the vacation policy?",
     *     "How many vacation days do employees get?",
     *     "Can vacation days be carried over?"
     *   ]
     * }
     */
    @PostMapping("/multi-ask")
    public ResponseEntity<Map<String, Object>> multiAsk(@RequestBody Map<String, Object> request) {
        @SuppressWarnings("unchecked")
        List<String> questions = (List<String>) request.get("questions");
        
        log.info("Multi-query RAG: {} questions", questions.size());
        
        List<Map<String, String>> answers = questions.stream()
            .map(question -> {
                String answer = ragService.ask(question);
                return Map.of("question", question, "answer", answer);
            })
            .collect(Collectors.toList());
        
        Map<String, Object> response = new HashMap<>();
        response.put("totalQuestions", questions.size());
        response.put("answers", answers);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Get example questions to try
     * GET /api/rag/examples
     */
    @GetMapping("/examples")
    public ResponseEntity<Map<String, Object>> getExamples() {
        Map<String, List<String>> examples = new HashMap<>();
        
        examples.put("HR Policies", List.of(
            "What is the vacation policy?",
            "How many vacation days do I get?",
            "What is the remote work policy?",
            "How does health insurance work?",
            "Can I work from home?"
        ));
        
        examples.put("Technical Support", List.of(
            "How do I reset my password?",
            "How do I access the VPN?",
            "What software is available?"
        ));
        
        examples.put("Finance", List.of(
            "How do I submit an expense report?",
            "What is the reimbursement process?"
        ));
        
        examples.put("Product Information", List.of(
            "What are the pricing plans?",
            "What features are in the Enterprise plan?",
            "What is included in the Starter plan?"
        ));
        
        Map<String, Object> response = new HashMap<>();
        response.put("categories", examples);
        response.put("totalExamples", examples.values().stream()
            .mapToInt(List::size)
            .sum());
        
        return ResponseEntity.ok(response);
    }
}
