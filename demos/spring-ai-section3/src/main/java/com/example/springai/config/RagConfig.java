package com.example.springai.config;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.File;

/**
 * Configuration for RAG (Retrieval Augmented Generation)
 * Sets up Vector Store and Embedding Model
 */
@Configuration
public class RagConfig {
    
    private static final String VECTOR_STORE_FILE = "vector-store.json";
    
    /**
     * Create SimpleVectorStore (in-memory)
     * In production, consider PostgreSQL + pgvector, Pinecone, or Weaviate
     */
    @Bean
    public VectorStore vectorStore(EmbeddingModel embeddingModel) {
        SimpleVectorStore vectorStore = new SimpleVectorStore(embeddingModel);
        
        // Load existing vector store if it exists (persistence across restarts)
        File vectorStoreFile = new File(VECTOR_STORE_FILE);
        if (vectorStoreFile.exists()) {
            vectorStore.load(vectorStoreFile);
        }
        
        return vectorStore;
    }
    
    /**
     * Note: EmbeddingModel is auto-configured by Spring AI
     * using spring.ai.openai.embedding.* properties
     */
}
