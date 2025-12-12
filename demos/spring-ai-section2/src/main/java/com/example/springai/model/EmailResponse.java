package com.example.springai.model;

/**
 * Email Generation Response
 */
public record EmailResponse(
    String subject,
    String greeting,
    String body,
    String closing,
    String signature
) {}
