package com.example.springai.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

/**
 * Demonstrates various prompt template techniques
 */
@Service
@Slf4j
public class PromptTemplateService {

    private final ChatClient chatClient;

    public PromptTemplateService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    /**
     * Basic template with simple parameters
     */
    public String greetUser(String name, String language) {
        log.info("Greeting user: {} in {}", name, language);

        String template = """
                Greet {name} in {language} in a friendly and warm way.
                Keep the greeting short (1-2 sentences).
                """;

        return chatClient.prompt()
                .user(u -> u.text(template)
                        .param("name", name)
                        .param("language", language))
                .call()
                .content();
    }

    /**
     * Complex template with multiple parameters and formatting
     */
    public String generateProductDescription(
            String productName,
            String category,
            String features,
            double price) {

        log.info("Generating product description for: {}", productName);

        String template = """
                You are a professional product copywriter.

                Product Details:
                - Name: {name}
                - Category: {category}
                - Key Features: {features}
                - Price: ${price}

                Write a compelling product description that:
                1. Highlights the key features
                2. Appeals to the target audience
                3. Is 2-3 sentences long
                4. Includes a subtle call-to-action
                5. Uses persuasive but honest language

                Focus on benefits, not just features.
                """;

        return chatClient.prompt()
                .user(u -> u.text(template)
                        .param("name", productName)
                        .param("category", category)
                        .param("features", features)
                        .param("price", String.valueOf(price)))
                .call()
                .content();
    }

    /**
     * Template with conditional logic guidance
     */
    public String generateResponse(String userQuery, String userLevel) {
        log.info("Generating response for {} level user", userLevel);

        String template = """
                The user is a {level} level programmer.

                Question: {query}

                Provide an answer appropriate for their level:
                - If beginner: Use simple language, explain concepts, provide examples
                - If intermediate: Assume basic knowledge, focus on best practices
                - If expert: Be concise, discuss advanced topics, mention edge cases
                """;

        return chatClient.prompt()
                .user(u -> u.text(template)
                        .param("level", userLevel)
                        .param("query", userQuery))
                .call()
                .content();
    }

    /**
     * Template for code explanation with context
     */
    public String explainCode(String code, String programmingLanguage, String focusArea) {
        log.info("Explaining {} code, focusing on: {}", programmingLanguage, focusArea);

        String template = """
                Explain the following {language} code.

                Code:
                ```{language}
                {code}
                ```

                Focus your explanation on: {focus}

                Structure your explanation:
                1. Overview: What the code does
                2. Key concepts: Important patterns or techniques used
                3. Focus area: Detailed explanation of {focus}
                4. Potential improvements: If any

                Keep it concise and clear.
                """;

        return chatClient.prompt()
                .user(u -> u.text(template)
                        .param("language", programmingLanguage)
                        .param("code", code)
                        .param("focus", focusArea))
                .call()
                .content();
    }

    /**
     * Template with examples in the prompt
     */
    public String translateTechnicalTerm(String term, String fromLanguage, String toLanguage) {
        log.info("Translating {} from {} to {}", term, fromLanguage, toLanguage);

        String template = """
                You are a technical translator specializing in programming terminology.

                Translate the programming term "{term}" from {from} to {to}.

                Provide:
                1. The direct translation
                2. Common usage in {to}
                3. A brief example sentence

                Example format:
                Translation: [translated term]
                Usage: [how it's commonly used]
                Example: [sentence using the term]
                """;

        return chatClient.prompt()
                .user(u -> u.text(template)
                        .param("term", term)
                        .param("from", fromLanguage)
                        .param("to", toLanguage))
                .call()
                .content();
    }

    /**
     * Multi-step template for complex tasks
     */
    public String createLearningPath(String topic, String timeframe, String currentLevel) {
        log.info("Creating learning path for: {}", topic);

        String template = """
                Create a personalized learning path for someone who wants to learn {topic}.

                Context:
                - Current level: {level}
                - Available time: {time}
                - Goal: Gain practical proficiency

                Provide a structured learning path with:
                1. Week-by-week breakdown
                2. Specific topics to cover each week
                3. Recommended resources (books, courses, practice projects)
                4. Milestones to track progress

                Make it realistic and actionable for the given timeframe.
                """;

        return chatClient.prompt()
                .user(u -> u.text(template)
                        .param("topic", topic)
                        .param("level", currentLevel)
                        .param("time", timeframe))
                .call()
                .content();
    }
}
