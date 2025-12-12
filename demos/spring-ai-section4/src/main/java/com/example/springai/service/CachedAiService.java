package com.example.springai.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * Caching service to reduce AI API calls and costs
 */
@Service
@Slf4j
public class CachedAiService {
    
    private final ChatClient chatClient;
    private final CacheManager cacheManager;
    
    public CachedAiService(ChatClient chatClient, CacheManager cacheManager) {
        this.chatClient = chatClient;
        this.cacheManager = cacheManager;
    }
    
    /**
     * Query with automatic caching using Spring Cache
     */
    @Cacheable(value = "ai-responses", key = "#question.toLowerCase()")
    public String cachedQuery(String question) {
        log.info("Cache MISS - calling AI API for: {}", question);
        
        String response = chatClient.prompt()
            .user(question)
            .call()
            .content();
        
        log.info("Response cached for future use");
        return response;
    }
    
    /**
     * Query with manual cache checking
     */
    public CachedResponse manualCachedQuery(String question) {
        Cache cache = cacheManager.getCache("ai-responses");
        String cacheKey = question.toLowerCase();
        
        // Check cache
        Cache.ValueWrapper cached = cache != null ? cache.get(cacheKey) : null;
        
        if (cached != null) {
            log.info("Cache HIT for question: {}", question);
            return new CachedResponse(
                question,
                (String) cached.get(),
                true,
                0L
            );
        }
        
        log.info("Cache MISS - calling AI API");
        long startTime = System.currentTimeMillis();
        
        // Call AI
        String response = chatClient.prompt()
            .user(question)
            .call()
            .content();
        
        long duration = System.currentTimeMillis() - startTime;
        
        // Cache response
        if (cache != null) {
            cache.put(cacheKey, response);
        }
        
        return new CachedResponse(
            question,
            response,
            false,
            duration
        );
    }
    
    /**
     * Get cache statistics
     */
    public CacheStats getCacheStats() {
        Cache cache = cacheManager.getCache("ai-responses");
        
        if (cache instanceof com.github.benmanes.caffeine.cache.Cache) {
            var caffeineCache = ((org.springframework.cache.caffeine.CaffeineCache) cache)
                .getNativeCache();
            
            var stats = caffeineCache.stats();
            
            return new CacheStats(
                stats.requestCount(),
                stats.hitCount(),
                stats.missCount(),
                stats.hitRate() * 100,
                caffeineCache.estimatedSize()
            );
        }
        
        return new CacheStats(0, 0, 0, 0.0, 0);
    }
    
    /**
     * Clear all cached responses
     */
    public void clearCache() {
        Cache cache = cacheManager.getCache("ai-responses");
        if (cache != null) {
            cache.clear();
            log.info("AI response cache cleared");
        }
    }
    
    public record CachedResponse(
        String question,
        String answer,
        boolean fromCache,
        long apiCallDurationMs
    ) {}
    
    public record CacheStats(
        long totalRequests,
        long hits,
        long misses,
        double hitRate,
        long cachedEntries
    ) {}
}
