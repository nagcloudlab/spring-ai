package com.example.springai.config;

import com.example.springai.function.CalculatorFunction;
import com.example.springai.function.SendEmailFunction;
import com.example.springai.function.StockPriceFunction;
import com.example.springai.function.WeatherFunction;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Configuration for production patterns
 */
@Configuration
public class ProductionConfig {
    
    /**
     * ChatClient with all functions registered
     */
    @Bean
    public ChatClient chatClient(
            ChatClient.Builder builder,
            WeatherFunction weatherFunction,
            StockPriceFunction stockPriceFunction,
            SendEmailFunction sendEmailFunction,
            CalculatorFunction calculatorFunction) {
        
        return builder
            .defaultFunctions(
                weatherFunction,
                stockPriceFunction,
                sendEmailFunction,
                calculatorFunction
            )
            .defaultSystem("""
                You are a helpful assistant with access to various functions.
                When users ask about weather, stocks, calculations, or sending emails,
                use the appropriate function to provide accurate, real-time information.
                Always be concise and helpful.
                """)
            .build();
    }
    
    /**
     * Cache manager for response caching
     */
    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(
            "ai-responses",
            "token-usage",
            "rate-limits"
        );
        
        cacheManager.setCaffeine(Caffeine.newBuilder()
            .maximumSize(1000)
            .expireAfterWrite(1, TimeUnit.HOURS)
            .recordStats());
        
        return cacheManager;
    }
}
