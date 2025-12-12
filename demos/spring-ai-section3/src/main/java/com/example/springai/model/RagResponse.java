package com.example.springai.model;

import java.util.List;
import java.util.Map;

/**
 * RAG Response with answer and sources
 */
public record RagResponse(
    String question,
    String answer,
    List<Source> sources,
    int totalSourcesFound
) {
    /**
     * Source document information
     */
    public record Source(
        String content,
        Map<String, Object> metadata,
        double relevanceScore
    ) {}
}
