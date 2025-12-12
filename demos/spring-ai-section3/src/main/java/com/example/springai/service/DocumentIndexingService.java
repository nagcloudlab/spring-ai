package com.example.springai.service;

import com.example.springai.model.DocumentInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Service for indexing documents into the vector store
 */
@Service
@Slf4j
public class DocumentIndexingService {
    
    private final VectorStore vectorStore;
    private final Map<String, DocumentInfo> indexedDocuments = new HashMap<>();
    
    public DocumentIndexingService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }
    
    /**
     * Index a PDF document
     */
    public DocumentInfo indexPdfDocument(Resource pdfResource, Map<String, Object> customMetadata) {
        log.info("Starting to index PDF document: {}", pdfResource.getFilename());
        
        try {
            // 1. Configure PDF reader
            PdfDocumentReaderConfig config = PdfDocumentReaderConfig.builder()
                .withPageExtractedTextFormatter(new ExtractedTextFormatter.Builder()
                    .withNumberOfBottomTextLinesToDelete(3)
                    .withNumberOfTopPagesToSkipBeforeDelete(1)
                    .build())
                .withPagesPerDocument(1)
                .build();
            
            // 2. Read PDF
            PagePdfDocumentReader pdfReader = new PagePdfDocumentReader(pdfResource, config);
            List<Document> documents = pdfReader.get();
            log.info("Read {} pages from PDF", documents.size());
            
            // 3. Add custom metadata
            String documentId = UUID.randomUUID().toString();
            documents.forEach(doc -> {
                Map<String, Object> metadata = new HashMap<>(doc.getMetadata());
                metadata.put("document_id", documentId);
                metadata.put("filename", pdfResource.getFilename());
                metadata.put("type", "pdf");
                metadata.putAll(customMetadata);
                doc.setMetadata(metadata);
            });
            
            // 4. Split documents into chunks
            TokenTextSplitter splitter = new TokenTextSplitter(
                800,  // default chunk size
                100,  // overlap
                5,    // min chunk size
                10000 // max chunk size
            );
            List<Document> chunks = splitter.apply(documents);
            log.info("Split into {} chunks", chunks.size());
            
            // 5. Add to vector store
            vectorStore.add(chunks);
            log.info("Successfully indexed {} chunks", chunks.size());
            
            // 6. Store document info
            DocumentInfo docInfo = new DocumentInfo(
                documentId,
                pdfResource.getFilename(),
                "pdf",
                chunks.size(),
                customMetadata
            );
            indexedDocuments.put(documentId, docInfo);
            
            return docInfo;
            
        } catch (Exception e) {
            log.error("Failed to index PDF document", e);
            throw new RuntimeException("Failed to index PDF document", e);
        }
    }
    
    /**
     * Index plain text content
     */
    public DocumentInfo indexTextContent(String content, String filename, Map<String, Object> customMetadata) {
        log.info("Indexing text content: {}", filename);
        
        try {
            String documentId = UUID.randomUUID().toString();
            
            // Create document with metadata
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("document_id", documentId);
            metadata.put("filename", filename);
            metadata.put("type", "text");
            metadata.putAll(customMetadata);
            
            Document document = new Document(content, metadata);
            
            // Split into chunks
            TokenTextSplitter splitter = new TokenTextSplitter(800, 100, 5, 10000);
            List<Document> chunks = splitter.apply(List.of(document));
            log.info("Split into {} chunks", chunks.size());
            
            // Add to vector store
            vectorStore.add(chunks);
            log.info("Successfully indexed {} chunks", chunks.size());
            
            // Store document info
            DocumentInfo docInfo = new DocumentInfo(
                documentId,
                filename,
                "text",
                chunks.size(),
                customMetadata
            );
            indexedDocuments.put(documentId, docInfo);
            
            return docInfo;
            
        } catch (Exception e) {
            log.error("Failed to index text content", e);
            throw new RuntimeException("Failed to index text content", e);
        }
    }
    
    /**
     * Index multiple text documents (e.g., FAQs)
     */
    public DocumentInfo indexFaqDocuments(List<FaqEntry> faqs, Map<String, Object> customMetadata) {
        log.info("Indexing {} FAQ entries", faqs.size());
        
        try {
            String documentId = UUID.randomUUID().toString();
            List<Document> documents = faqs.stream()
                .map(faq -> {
                    String content = String.format("Q: %s\nA: %s", faq.question(), faq.answer());
                    Map<String, Object> metadata = new HashMap<>();
                    metadata.put("document_id", documentId);
                    metadata.put("type", "faq");
                    metadata.put("category", faq.category());
                    metadata.putAll(customMetadata);
                    return new Document(content, metadata);
                })
                .toList();
            
            // Add to vector store (no splitting needed for FAQs)
            vectorStore.add(documents);
            log.info("Successfully indexed {} FAQ entries", faqs.size());
            
            // Store document info
            DocumentInfo docInfo = new DocumentInfo(
                documentId,
                "faqs.txt",
                "faq",
                faqs.size(),
                customMetadata
            );
            indexedDocuments.put(documentId, docInfo);
            
            return docInfo;
            
        } catch (Exception e) {
            log.error("Failed to index FAQ documents", e);
            throw new RuntimeException("Failed to index FAQ documents", e);
        }
    }
    
    /**
     * Get all indexed documents
     */
    public List<DocumentInfo> getAllIndexedDocuments() {
        return List.copyOf(indexedDocuments.values());
    }
    
    /**
     * FAQ entry record
     */
    public record FaqEntry(
        String question,
        String answer,
        String category
    ) {}
}
