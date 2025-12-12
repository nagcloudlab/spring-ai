package com.example.springai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {

    /**
     * Default ChatClient with standard configuration
     */
    @Bean
    public ChatClient defaultChatClient(ChatClient.Builder builder) {
        return builder
                .defaultOptions(OpenAiChatOptions.builder()
                        .withTemperature(0.7)
                        .withMaxTokens(500)
                        .build())
                .build();
    }

    /**
     * Technical assistant with specific system prompt
     */
    @Bean("technicalAssistant")
    public ChatClient technicalAssistant(ChatClient.Builder builder) {
        return builder
                .defaultSystem("""
                        You are a helpful technical assistant specializing in software development.
                        Provide clear, concise answers with examples when appropriate.
                        Use simple language and avoid jargon unless necessary.
                        Format code examples with proper syntax.
                        """)
                .defaultOptions(OpenAiChatOptions.builder()
                        .withTemperature(0.5)
                        .withMaxTokens(800)
                        .build())
                .build();
    }

    /**
     * Creative writer with higher temperature
     */
    @Bean("creativeWriter")
    public ChatClient creativeWriter(ChatClient.Builder builder) {
        return builder
                .defaultSystem("""
                        You are a creative writer with a vivid imagination.
                        Write engaging, original content.
                        Use descriptive language and varied sentence structures.
                        Be creative and entertaining.
                        """)
                .defaultOptions(OpenAiChatOptions.builder()
                        .withTemperature(0.9)
                        .withMaxTokens(1000)
                        .build())
                .build();
    }

    /**
     * Professional email writer
     */
    @Bean("emailAssistant")
    public ChatClient emailAssistant(ChatClient.Builder builder) {
        return builder
                .defaultSystem("""
                        You are a professional email writing assistant.
                        Write clear, professional, and concise emails.
                        Use appropriate greetings and closings.
                        Maintain a friendly yet professional tone.
                        Keep emails brief and to the point.
                        """)
                .defaultOptions(OpenAiChatOptions.builder()
                        .withTemperature(0.6)
                        .withMaxTokens(600)
                        .build())
                .build();
    }
}
