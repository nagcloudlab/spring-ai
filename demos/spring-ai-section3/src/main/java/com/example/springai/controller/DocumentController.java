package com.example.springai.controller;

import com.example.springai.model.DocumentInfo;
import com.example.springai.service.DocumentIndexingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controller for document indexing operations
 */
@RestController
@RequestMapping("/api/documents")
@Slf4j
public class DocumentController {
    
    private final DocumentIndexingService indexingService;
    
    public DocumentController(DocumentIndexingService indexingService) {
        this.indexingService = indexingService;
    }
    
    /**
     * Index text content
     * POST /api/documents/text
     * Body: {
     *   "content": "Your text content...",
     *   "filename": "document.txt",
     *   "metadata": {"category": "HR", "type": "policy"}
     * }
     */
    @PostMapping("/text")
    public ResponseEntity<DocumentInfo> indexText(@RequestBody Map<String, Object> request) {
        log.info("Received request to index text content");
        
        String content = (String) request.get("content");
        String filename = (String) request.getOrDefault("filename", "document.txt");
        
        @SuppressWarnings("unchecked")
        Map<String, Object> metadata = (Map<String, Object>) request.getOrDefault("metadata", new HashMap<>());
        
        DocumentInfo docInfo = indexingService.indexTextContent(content, filename, metadata);
        
        return ResponseEntity.ok(docInfo);
    }
    
    /**
     * Index FAQ entries
     * POST /api/documents/faqs
     * Body: {
     *   "faqs": [
     *     {"question": "Q1?", "answer": "A1", "category": "Tech"},
     *     {"question": "Q2?", "answer": "A2", "category": "HR"}
     *   ],
     *   "metadata": {"department": "Support"}
     * }
     */
    @PostMapping("/faqs")
    public ResponseEntity<DocumentInfo> indexFaqs(@RequestBody Map<String, Object> request) {
        log.info("Received request to index FAQs");
        
        @SuppressWarnings("unchecked")
        List<Map<String, String>> faqMaps = (List<Map<String, String>>) request.get("faqs");
        
        List<DocumentIndexingService.FaqEntry> faqs = faqMaps.stream()
            .map(map -> new DocumentIndexingService.FaqEntry(
                map.get("question"),
                map.get("answer"),
                map.get("category")
            ))
            .toList();
        
        @SuppressWarnings("unchecked")
        Map<String, Object> metadata = (Map<String, Object>) request.getOrDefault("metadata", new HashMap<>());
        
        DocumentInfo docInfo = indexingService.indexFaqDocuments(faqs, metadata);
        
        return ResponseEntity.ok(docInfo);
    }
    
    /**
     * Get all indexed documents
     * GET /api/documents
     */
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllDocuments() {
        log.info("Received request to get all indexed documents");
        
        List<DocumentInfo> documents = indexingService.getAllIndexedDocuments();
        
        Map<String, Object> response = new HashMap<>();
        response.put("totalDocuments", documents.size());
        response.put("documents", documents);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Health check
     * GET /api/documents/health
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        List<DocumentInfo> documents = indexingService.getAllIndexedDocuments();
        
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("indexedDocuments", documents.size());
        health.put("totalChunks", documents.stream()
            .mapToInt(DocumentInfo::chunkCount)
            .sum());
        
        return ResponseEntity.ok(health);
    }
}
