package com.example.springai.function;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Description;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.function.Function;

/**
 * Email sending function - simulates sending emails
 */
@Component
@Slf4j
@Description("Send an email to a recipient")
public class SendEmailFunction implements Function<SendEmailFunction.Request, SendEmailFunction.Response> {
    
    @Override
    public Response apply(Request request) {
        log.info("Send email function called - To: {}, Subject: {}", 
            request.to(), request.subject());
        
        // Validate email
        if (!request.to().contains("@")) {
            return new Response(
                false,
                "Invalid email address",
                null
            );
        }
        
        // Simulate sending email
        try {
            Thread.sleep(200); // Simulate network delay
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Log email details (in production, actually send the email)
        log.info("Email sent successfully - To: {}, Subject: {}, Body length: {} chars", 
            request.to(), request.subject(), request.body().length());
        
        return new Response(
            true,
            "Email sent successfully",
            LocalDateTime.now().toString()
        );
    }
    
    public record Request(
        @JsonProperty(required = true, value = "to")
        @JsonPropertyDescription("Recipient email address")
        String to,
        
        @JsonProperty(required = true, value = "subject")
        @JsonPropertyDescription("Email subject")
        String subject,
        
        @JsonProperty(required = true, value = "body")
        @JsonPropertyDescription("Email body content")
        String body
    ) {}
    
    public record Response(
        boolean success,
        String message,
        String sentAt
    ) {}
}
