package com.example.springai.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller demonstrating function calling capabilities
 */
@RestController
@RequestMapping("/api/functions")
@Slf4j
public class FunctionCallingController {
    
    private final ChatClient chatClient;
    
    public FunctionCallingController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }
    
    /**
     * AI will automatically call appropriate functions
     * POST /api/functions/ask
     * Body: {"question": "What's the weather in New York?"}
     */
    @PostMapping("/ask")
    public Map<String, String> ask(@RequestBody Map<String, String> request) {
        String question = request.get("question");
        log.info("Function calling query: {}", question);
        
        // AI will automatically detect and call appropriate functions
        String response = chatClient.prompt()
            .user(question)
            .call()
            .content();
        
        return Map.of(
            "question", question,
            "answer", response
        );
    }
    
    /**
     * Get examples of questions that trigger functions
     */
    @GetMapping("/examples")
    public Map<String, Object> getExamples() {
        return Map.of(
            "weather", Map.of(
                "description", "Get weather information",
                "examples", new String[]{
                    "What's the weather in New York?",
                    "How's the weather in San Francisco?",
                    "Is it raining in Seattle?"
                }
            ),
            "stocks", Map.of(
                "description", "Get stock prices",
                "examples", new String[]{
                    "What's the price of Apple stock?",
                    "What is GOOGL trading at?",
                    "Show me the current price of MSFT"
                }
            ),
            "calculator", Map.of(
                "description", "Perform calculations",
                "examples", new String[]{
                    "What is 25 times 37?",
                    "Calculate 156 divided by 12",
                    "Add 543 and 789"
                }
            ),
            "email", Map.of(
                "description", "Send emails",
                "examples", new String[]{
                    "Send an email to john@example.com about the meeting",
                    "Email sarah@example.com with the report summary"
                }
            )
        );
    }
}
