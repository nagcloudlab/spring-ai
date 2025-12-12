package com.example.springai.model;

import java.util.Map;

/**
 * Information about indexed documents
 */
public record DocumentInfo(
    String id,
    String filename,
    String type,
    int chunkCount,
    Map<String, Object> metadata
) {}
