package com.example.springai.model;

import java.util.List;

/**
 * Sentiment Analysis Response
 */
public record SentimentAnalysis(
    String sentiment,      // "positive", "negative", "neutral"
    double confidence,     // 0.0 to 1.0
    String explanation,
    List<String> keywords
) {}
