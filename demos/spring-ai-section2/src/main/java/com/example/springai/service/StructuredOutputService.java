package com.example.springai.service;

import com.example.springai.exception.AiServiceException;
import com.example.springai.model.CodeReview;
import com.example.springai.model.ProductRecommendation;
import com.example.springai.model.SentimentAnalysis;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

/**
 * Demonstrates structured outputs using Java Records
 */
@Service
@Slf4j
public class StructuredOutputService {
    
    private final ChatClient chatClient;
    
    public StructuredOutputService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }
    
    /**
     * Analyze sentiment of text and return structured response
     */
    public SentimentAnalysis analyzeSentiment(String text) {
        log.info("Analyzing sentiment of text");
        
        String template = """
            Analyze the sentiment of the following text.
            
            Text: {text}
            
            Respond in JSON format with:
            - sentiment: one of "positive", "negative", or "neutral"
            - confidence: a decimal number between 0.0 and 1.0
            - explanation: brief explanation (1-2 sentences)
            - keywords: list of 3-5 key words that influenced the sentiment
            
            Be objective and accurate in your analysis.
            """;
        
        try {
            return chatClient.prompt()
                .user(u -> u.text(template)
                    .param("text", text))
                .call()
                .entity(SentimentAnalysis.class);
        } catch (Exception e) {
            log.error("Failed to analyze sentiment", e);
            throw new AiServiceException("Failed to analyze sentiment", e);
        }
    }
    
    /**
     * Review code and return structured feedback
     */
    public CodeReview reviewCode(String code, String language) {
        log.info("Reviewing {} code", language);
        
        String template = """
            You are an expert code reviewer.
            
            Review the following {language} code:
            
            ```{language}
            {code}
            ```
            
            Provide a structured code review in JSON format with:
            - overallQuality: one of "excellent", "good", "fair", or "needs improvement"
            - rating: integer from 1 to 10
            - strengths: list of 2-4 positive aspects
            - improvements: list of 2-4 suggested improvements
            - criticalIssues: list of critical bugs or security issues (empty if none)
            - summary: brief overall summary (1-2 sentences)
            
            Be constructive and specific in your feedback.
            """;
        
        try {
            return chatClient.prompt()
                .user(u -> u.text(template)
                    .param("code", code)
                    .param("language", language))
                .call()
                .entity(CodeReview.class);
        } catch (Exception e) {
            log.error("Failed to review code", e);
            throw new AiServiceException("Failed to review code", e);
        }
    }
    
    /**
     * Generate product recommendation based on preferences
     */
    public ProductRecommendation recommendProduct(String userPreferences, String budget) {
        log.info("Generating product recommendation");
        
        String template = """
            You are a product recommendation expert.
            
            User preferences: {preferences}
            Budget: {budget}
            
            Recommend ONE product that best matches these preferences.
            
            Respond in JSON format with:
            - productName: specific product name
            - category: product category
            - priceRange: estimated price range
            - reasons: list of 3-5 reasons why this product is a good match
            - confidenceScore: integer from 1 to 100 indicating confidence in recommendation
            - targetAudience: who this product is best suited for
            
            Be specific and practical in your recommendation.
            """;
        
        try {
            return chatClient.prompt()
                .user(u -> u.text(template)
                    .param("preferences", userPreferences)
                    .param("budget", budget))
                .call()
                .entity(ProductRecommendation.class);
        } catch (Exception e) {
            log.error("Failed to generate recommendation", e);
            throw new AiServiceException("Failed to generate recommendation", e);
        }
    }
    
    /**
     * Parse resume and extract structured information
     */
    public record ResumeInfo(
        String name,
        String email,
        int yearsOfExperience,
        java.util.List<String> skills,
        java.util.List<String> previousRoles,
        String summary
    ) {}
    
    public ResumeInfo parseResume(String resumeText) {
        log.info("Parsing resume");
        
        String template = """
            Extract key information from the following resume text:
            
            {resume}
            
            Provide structured data in JSON format with:
            - name: candidate's full name
            - email: email address
            - yearsOfExperience: total years of professional experience (integer)
            - skills: list of technical skills
            - previousRoles: list of 3-5 most recent job titles
            - summary: brief 2-sentence career summary
            
            If any field is not found, provide reasonable defaults.
            """;
        
        try {
            return chatClient.prompt()
                .user(u -> u.text(template)
                    .param("resume", resumeText))
                .call()
                .entity(ResumeInfo.class);
        } catch (Exception e) {
            log.error("Failed to parse resume", e);
            throw new AiServiceException("Failed to parse resume", e);
        }
    }
    
    /**
     * Analyze meeting notes and extract action items
     */
    public record MeetingAnalysis(
        String meetingTitle,
        java.util.List<String> keyDecisions,
        java.util.List<ActionItem> actionItems,
        String nextSteps
    ) {
        public record ActionItem(
            String task,
            String assignee,
            String priority,  // "high", "medium", "low"
            String dueDate
        ) {}
    }
    
    public MeetingAnalysis analyzeMeetingNotes(String notes) {
        log.info("Analyzing meeting notes");
        
        String template = """
            Analyze the following meeting notes and extract structured information:
            
            {notes}
            
            Provide JSON format with:
            - meetingTitle: inferred title or topic
            - keyDecisions: list of important decisions made
            - actionItems: list of action items, each with:
              * task: what needs to be done
              * assignee: who is responsible (or "unassigned")
              * priority: "high", "medium", or "low"
              * dueDate: due date if mentioned (or "not specified")
            - nextSteps: summary of what happens next
            
            Be thorough and extract all action items mentioned.
            """;
        
        try {
            return chatClient.prompt()
                .user(u -> u.text(template)
                    .param("notes", notes))
                .call()
                .entity(MeetingAnalysis.class);
        } catch (Exception e) {
            log.error("Failed to analyze meeting notes", e);
            throw new AiServiceException("Failed to analyze meeting notes", e);
        }
    }
}
