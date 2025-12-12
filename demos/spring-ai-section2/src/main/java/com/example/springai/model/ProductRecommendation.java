package com.example.springai.model;

import java.util.List;

/**
 * Product Recommendation Response
 */
public record ProductRecommendation(
    String productName,
    String category,
    String priceRange,
    List<String> reasons,
    int confidenceScore,  // 1-100
    String targetAudience
) {}
