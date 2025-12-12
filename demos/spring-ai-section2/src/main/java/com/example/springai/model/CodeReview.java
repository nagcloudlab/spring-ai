package com.example.springai.model;

import java.util.List;

/**
 * Code Review Response
 */
public record CodeReview(
    String overallQuality,      // "excellent", "good", "fair", "needs improvement"
    int rating,                 // 1-10
    List<String> strengths,
    List<String> improvements,
    List<String> criticalIssues,
    String summary
) {}
