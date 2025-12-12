package com.example.springai.controller;

import com.example.springai.service.PromptTemplateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller demonstrating prompt templates
 */
@RestController
@RequestMapping("/api/templates")
@Slf4j
public class PromptTemplateController {
    
    private final PromptTemplateService templateService;
    
    public PromptTemplateController(PromptTemplateService templateService) {
        this.templateService = templateService;
    }
    
    /**
     * Simple greeting with parameters
     * Example: POST /api/templates/greet
     * Body: {"name": "John", "language": "Spanish"}
     */
    @PostMapping("/greet")
    public Map<String, String> greet(@RequestBody Map<String, String> request) {
        String name = request.get("name");
        String language = request.get("language");
        
        String greeting = templateService.greetUser(name, language);
        
        return Map.of(
            "name", name,
            "language", language,
            "greeting", greeting
        );
    }
    
    /**
     * Generate product description
     * Example: POST /api/templates/product-description
     * Body: {
     *   "productName": "Wireless Headphones",
     *   "category": "Electronics",
     *   "features": "Noise cancellation, 30-hour battery, Bluetooth 5.0",
     *   "price": 199.99
     * }
     */
    @PostMapping("/product-description")
    public Map<String, Object> generateProductDescription(@RequestBody Map<String, Object> request) {
        String productName = (String) request.get("productName");
        String category = (String) request.get("category");
        String features = (String) request.get("features");
        double price = Double.parseDouble(request.get("price").toString());
        
        String description = templateService.generateProductDescription(
            productName, category, features, price);
        
        return Map.of(
            "product", productName,
            "description", description
        );
    }
    
    /**
     * Get response tailored to user level
     * Example: POST /api/templates/tailored-response
     * Body: {"query": "What is polymorphism?", "userLevel": "beginner"}
     */
    @PostMapping("/tailored-response")
    public Map<String, String> getTailoredResponse(@RequestBody Map<String, String> request) {
        String query = request.get("query");
        String userLevel = request.get("userLevel");
        
        String response = templateService.generateResponse(query, userLevel);
        
        return Map.of(
            "query", query,
            "userLevel", userLevel,
            "response", response
        );
    }
    
    /**
     * Explain code with focus area
     * Example: POST /api/templates/explain-code
     * Body: {
     *   "code": "public class Test { ... }",
     *   "language": "Java",
     *   "focusArea": "performance"
     * }
     */
    @PostMapping("/explain-code")
    public Map<String, String> explainCode(@RequestBody Map<String, String> request) {
        String code = request.get("code");
        String language = request.get("language");
        String focusArea = request.get("focusArea");
        
        String explanation = templateService.explainCode(code, language, focusArea);
        
        return Map.of(
            "language", language,
            "focusArea", focusArea,
            "explanation", explanation
        );
    }
    
    /**
     * Translate technical term
     * Example: POST /api/templates/translate-term
     * Body: {
     *   "term": "variable",
     *   "fromLanguage": "English",
     *   "toLanguage": "Spanish"
     * }
     */
    @PostMapping("/translate-term")
    public Map<String, String> translateTerm(@RequestBody Map<String, String> request) {
        String term = request.get("term");
        String fromLanguage = request.get("fromLanguage");
        String toLanguage = request.get("toLanguage");
        
        String translation = templateService.translateTechnicalTerm(term, fromLanguage, toLanguage);
        
        return Map.of(
            "originalTerm", term,
            "from", fromLanguage,
            "to", toLanguage,
            "translation", translation
        );
    }
    
    /**
     * Create learning path
     * Example: POST /api/templates/learning-path
     * Body: {
     *   "topic": "Machine Learning",
     *   "timeframe": "3 months",
     *   "currentLevel": "beginner"
     * }
     */
    @PostMapping("/learning-path")
    public Map<String, String> createLearningPath(@RequestBody Map<String, String> request) {
        String topic = request.get("topic");
        String timeframe = request.get("timeframe");
        String currentLevel = request.get("currentLevel");
        
        String learningPath = templateService.createLearningPath(topic, timeframe, currentLevel);
        
        return Map.of(
            "topic", topic,
            "timeframe", timeframe,
            "currentLevel", currentLevel,
            "learningPath", learningPath
        );
    }
}
