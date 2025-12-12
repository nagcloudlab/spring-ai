package com.example.springai.controller;

import com.example.springai.model.CodeReview;
import com.example.springai.model.ProductRecommendation;
import com.example.springai.model.SentimentAnalysis;
import com.example.springai.service.StructuredOutputService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller demonstrating structured outputs
 */
@RestController
@RequestMapping("/api/structured")
@Slf4j
public class StructuredOutputController {
    
    private final StructuredOutputService structuredOutputService;
    
    public StructuredOutputController(StructuredOutputService structuredOutputService) {
        this.structuredOutputService = structuredOutputService;
    }
    
    /**
     * Analyze sentiment
     * Example: POST /api/structured/sentiment
     * Body: {"text": "I love this product! It exceeded all my expectations."}
     */
    @PostMapping("/sentiment")
    public SentimentAnalysis analyzeSentiment(@RequestBody Map<String, String> request) {
        String text = request.get("text");
        log.info("Analyzing sentiment");
        
        return structuredOutputService.analyzeSentiment(text);
    }
    
    /**
     * Review code
     * Example: POST /api/structured/code-review
     * Body: {
     *   "code": "public class Test { ... }",
     *   "language": "Java"
     * }
     */
    @PostMapping("/code-review")
    public CodeReview reviewCode(@RequestBody Map<String, String> request) {
        String code = request.get("code");
        String language = request.get("language");
        log.info("Reviewing {} code", language);
        
        return structuredOutputService.reviewCode(code, language);
    }
    
    /**
     * Get product recommendation
     * Example: POST /api/structured/recommend
     * Body: {
     *   "preferences": "Looking for noise-cancelling headphones for travel",
     *   "budget": "$200-300"
     * }
     */
    @PostMapping("/recommend")
    public ProductRecommendation recommendProduct(@RequestBody Map<String, String> request) {
        String preferences = request.get("preferences");
        String budget = request.get("budget");
        log.info("Generating product recommendation");
        
        return structuredOutputService.recommendProduct(preferences, budget);
    }
    
    /**
     * Parse resume
     * Example: POST /api/structured/parse-resume
     * Body: {"resumeText": "John Doe\njohn@email.com\n5 years experience..."}
     */
    @PostMapping("/parse-resume")
    public StructuredOutputService.ResumeInfo parseResume(@RequestBody Map<String, String> request) {
        String resumeText = request.get("resumeText");
        log.info("Parsing resume");
        
        return structuredOutputService.parseResume(resumeText);
    }
    
    /**
     * Analyze meeting notes
     * Example: POST /api/structured/meeting-analysis
     * Body: {"notes": "Team discussed Q1 goals. John will prepare report by Friday..."}
     */
    @PostMapping("/meeting-analysis")
    public StructuredOutputService.MeetingAnalysis analyzeMeeting(@RequestBody Map<String, String> request) {
        String notes = request.get("notes");
        log.info("Analyzing meeting notes");
        
        return structuredOutputService.analyzeMeetingNotes(notes);
    }
}
