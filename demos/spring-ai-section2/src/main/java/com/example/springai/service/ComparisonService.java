package com.example.springai.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Demonstrates the difference
 * between ChatModel (low-level)
 * and ChatClient (high-level) approaches
 */
@Service
@Slf4j
public class ComparisonService {
    
    private final ChatModel chatModel;
    private final ChatClient chatClient;
    
    public ComparisonService(ChatModel chatModel, ChatClient chatClient) {
        this.chatModel = chatModel;
        this.chatClient = chatClient;
    }
    
    /**
     * LOW-LEVEL APPROACH: Using ChatModel directly
     * More verbose, more control, more boilerplate
     */
    public String usingChatModel(String userMessage) {
        log.info("Using ChatModel (low-level approach)");
        
        // Step 1: Create messages manually
        Message systemMessage = new SystemMessage(
            "You are a helpful assistant."
        );
        Message userMsg = new UserMessage(userMessage);
        
        // Step 2: Create options
        OpenAiChatOptions options = OpenAiChatOptions.builder()
            .withTemperature(0.7)
            .withMaxTokens(500)
            .build();
        
        // Step 3: Create prompt with messages and options
        Prompt prompt = new Prompt(
            List.of(systemMessage, userMsg),
            options
        );
        
        // Step 4: Call the model
        ChatResponse response = chatModel.call(prompt);
        
        // Step 5: Extract content from response
        String content = response.getResult().getOutput().getContent();
        
        // Step 6: You also have access to metadata
        log.info("Token usage - Prompt: {}, Completion: {}, Total: {}",
            response.getMetadata().getUsage().getPromptTokens(),
            response.getMetadata().getUsage().getGenerationTokens(),
            response.getMetadata().getUsage().getTotalTokens());
        
        return content;
    }
    
    /**
     * HIGH-LEVEL APPROACH: Using ChatClient
     * Clean, fluent API, recommended for most cases
     */
    public String usingChatClient(String userMessage) {
        log.info("Using ChatClient (high-level approach)");
        // All in one fluent call!
        return chatClient.prompt()
            .system("You are a helpful assistant.")
            .user(userMessage)
            .options(OpenAiChatOptions.builder()
                .withTemperature(0.7)
                .withMaxTokens(500)
                .build())
            .call()
            .content();
    }
    
    /**
     * CHATMODEL WITH FULL RESPONSE: When you need metadata
     */
    public ChatResponse getFullResponse(String userMessage) {
        log.info("Getting full ChatResponse with metadata");
        
        Message systemMessage = new SystemMessage("You are a helpful assistant.");
        Message userMsg = new UserMessage(userMessage);
        
        Prompt prompt = new Prompt(List.of(systemMessage, userMsg));
        
        return chatModel.call(prompt);
    }
}
