package com.example.springai.service;

import com.example.springai.model.RagResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * RAG (Retrieval Augmented Generation) Service
 * Combines vector search with LLM generation
 */
@Service
@Slf4j
public class RagService {
    
    private final VectorStore vectorStore;
    private final ChatClient chatClient;
    
    public RagService(VectorStore vectorStore, ChatClient.Builder chatClientBuilder) {
        this.vectorStore = vectorStore;
        this.chatClient = chatClientBuilder
            .defaultSystem("""
                You are a helpful assistant that answers questions based on provided context.
                Always base your answers on the given context.
                If the answer is not in the context, say "I don't have information about that in my knowledge base."
                Be concise and accurate.
                """)
            .build();
    }
    
    /**
     * Simple RAG query - returns answer only
     */
    public String ask(String question) {
        log.info("RAG query: {}", question);

        // R - Retreival
        // 1. Search for relevant documents
        List<Document> relevantDocs = vectorStore.similaritySearch(
            SearchRequest.query(question).withTopK(3)
        );
        
        if (relevantDocs.isEmpty()) {
            log.warn("No relevant documents found for question: {}", question);
            return "I don't have any relevant information to answer that question.";
        }
        
        // 2. Build context from retrieved documents
        String context = relevantDocs.stream()
            .map(Document::getContent)
            .collect(Collectors.joining("\n\n---\n\n"));
        
        log.debug("Using context from {} documents", relevantDocs.size());


        // Augment
        // 3. Generate answer using context
        String promptTemplate = """
            Answer the following question based on the context provided.
            
            Context:
            {context}
            
            Question: {question}
            
            Answer:
            """;
        
        return chatClient.prompt()
            .user(u -> u.text(promptTemplate)
                .param("context", context)
                .param("question", question))
            .call()
            .content();
    }
    
    /**
     * RAG query with sources - returns answer and source documents
     */
    public RagResponse askWithSources(String question, int topK, double similarityThreshold) {
        log.info("RAG query with sources: {} (topK={}, threshold={})", question, topK, similarityThreshold);
        
        // 1. Search with similarity threshold
        List<Document> relevantDocs = vectorStore.similaritySearch(
            SearchRequest.query(question)
                .withTopK(topK)
                .withSimilarityThreshold(similarityThreshold)
        );
        
        if (relevantDocs.isEmpty()) {
            log.warn("No relevant documents found for question: {}", question);
            return new RagResponse(
                question,
                "I don't have any relevant information to answer that question.",
                List.of(),
                0
            );
        }
        
        // 2. Build context
        String context = relevantDocs.stream()
            .map(Document::getContent)
            .collect(Collectors.joining("\n\n---\n\n"));
        
        // 3. Generate answer
        String promptTemplate = """
            Answer the following question based on the context provided.
            
            Context:
            {context}
            
            Question: {question}
            
            Answer:
            """;
        
        String answer = chatClient.prompt()
            .user(u -> u.text(promptTemplate)
                .param("context", context)
                .param("question", question))
            .call()
            .content();
        
        // 4. Build sources
        List<RagResponse.Source> sources = relevantDocs.stream()
            .map(doc -> {
                // Extract similarity score from metadata (if available)
                double score = doc.getMetadata().containsKey("distance") 
                    ? 1.0 - (Double) doc.getMetadata().get("distance") 
                    : 0.0;
                
                return new RagResponse.Source(
                    doc.getContent(),
                    doc.getMetadata(),
                    score
                );
            })
            .toList();
        
        log.info("Generated answer with {} sources", sources.size());
        
        return new RagResponse(question, answer, sources, relevantDocs.size());
    }
    
    /**
     * RAG query with metadata filtering
     */
    public RagResponse askWithFilter(String question, String filterExpression, int topK) {
        log.info("RAG query with filter: {} (filter: {})", question, filterExpression);
        
        // Search with filter
        List<Document> relevantDocs = vectorStore.similaritySearch(
            SearchRequest.query(question)
                .withTopK(topK)
                .withFilterExpression(filterExpression)
        );
        
        if (relevantDocs.isEmpty()) {
            log.warn("No documents found matching filter: {}", filterExpression);
            return new RagResponse(
                question,
                "I don't have any relevant information matching your criteria.",
                List.of(),
                0
            );
        }
        
        // Build context and generate answer
        String context = relevantDocs.stream()
            .map(Document::getContent)
            .collect(Collectors.joining("\n\n---\n\n"));
        
        String promptTemplate = """
            Answer the following question based on the context provided.
            
            Context:
            {context}
            
            Question: {question}
            
            Answer:
            """;
        
        String answer = chatClient.prompt()
            .user(u -> u.text(promptTemplate)
                .param("context", context)
                .param("question", question))
            .call()
            .content();
        
        List<RagResponse.Source> sources = relevantDocs.stream()
            .map(doc -> new RagResponse.Source(
                doc.getContent(),
                doc.getMetadata(),
                0.0
            ))
            .toList();
        
        return new RagResponse(question, answer, sources, relevantDocs.size());
    }
    
    /**
     * Get similar documents without generating an answer
     * Useful for semantic search
     */
    public List<Document> semanticSearch(String query, int topK, double threshold) {
        log.info("Semantic search: {} (topK={}, threshold={})", query, topK, threshold);
        
        return vectorStore.similaritySearch(
            SearchRequest.query(query)
                .withTopK(topK)
                .withSimilarityThreshold(threshold)
        );
    }
}
