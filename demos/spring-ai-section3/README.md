# Spring AI - Section 3: RAG & Vector Stores

## Overview
Complete implementation of RAG (Retrieval Augmented Generation) using Spring AI, including vector stores, embeddings, document processing, and semantic search.

## What is RAG?

**RAG = Retrieval Augmented Generation**

RAG solves the AI hallucination problem by:
1. **Retrieving** relevant documents from your knowledge base
2. **Augmenting** the prompt with retrieved context
3. **Generating** answers based on actual documents

### Without RAG ❌
```
User: "What's our vacation policy?"
AI: "You get 30 days..." (WRONG - just guessing!)
```

### With RAG ✅
```
User: "What's our vacation policy?"
System: 
  1. Search documents → Find vacation policy
  2. Add policy to prompt as context
  3. AI answers based on actual policy
AI: "According to the policy, you get 15-25 days..." (CORRECT!)
```

## Prerequisites
- Java 17 or later
- Maven 3.6+
- OpenAI API Key (for both chat and embeddings)

## Quick Start

### 1. Set OpenAI API Key
```bash
export OPENAI_API_KEY=sk-your-api-key-here
```

### 2. Run the Application
```bash
mvn clean spring-boot:run
```

Application starts on http://localhost:8080

### 3. Test RAG Query
```bash
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "What is the vacation policy?"}'
```

## How It Works

### The RAG Pipeline

```
┌─────────────────────────────────────────┐
│ 1. INDEXING (Done on startup)          │
├─────────────────────────────────────────┤
│ Load Documents                          │
│      ↓                                  │
│ Split into Chunks (800 tokens)         │
│      ↓                                  │
│ Create Embeddings (vectors)            │
│      ↓                                  │
│ Store in Vector Store                  │
└─────────────────────────────────────────┘

┌─────────────────────────────────────────┐
│ 2. QUERYING (Every request)            │
├─────────────────────────────────────────┤
│ User Question                           │
│      ↓                                  │
│ Convert to Embedding                   │
│      ↓                                  │
│ Similarity Search                      │
│      ↓                                  │
│ Retrieve Top K Documents               │
│      ↓                                  │
│ Add Context to Prompt                  │
│      ↓                                  │
│ Generate Answer                        │
└─────────────────────────────────────────┘
```

## Sample Data

The application automatically loads sample documents on startup:

### 1. Company Policies
- Vacation Policy (15-25 days based on tenure)
- Remote Work Policy (hybrid 2-3 days)
- Health Insurance Policy (medical, dental, vision)

### 2. FAQs
- Technical Support (password reset, VPN, software)
- Finance (expense reports)
- General (dress code)

### 3. Product Information
- Enterprise Plan ($299/month)
- Professional Plan ($99/month)
- Starter Plan ($29/month)

## API Endpoints

### Document Management

#### Get All Indexed Documents
```bash
curl http://localhost:8080/api/documents
```

#### Index Text Content
```bash
curl -X POST http://localhost:8080/api/documents/text \
  -H "Content-Type: application/json" \
  -d '{
    "content": "Your document content here...",
    "filename": "my-document.txt",
    "metadata": {
      "category": "HR",
      "type": "policy",
      "department": "Human Resources"
    }
  }'
```

#### Index FAQ Entries
```bash
curl -X POST http://localhost:8080/api/documents/faqs \
  -H "Content-Type: application/json" \
  -d '{
    "faqs": [
      {
        "question": "How do I request time off?",
        "answer": "Submit requests through the HR portal...",
        "category": "HR"
      },
      {
        "question": "What is the parking policy?",
        "answer": "Free parking is available in lots A and B...",
        "category": "Facilities"
      }
    ],
    "metadata": {
      "department": "HR",
      "type": "faq"
    }
  }'
```

#### Health Check
```bash
curl http://localhost:8080/api/documents/health
```

---

### RAG Queries

#### 1. Simple Ask (Answer Only)
```bash
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "What is the vacation policy?"}'
```

**Response:**
```json
{
  "question": "What is the vacation policy?",
  "answer": "Full-time employees receive 15-25 vacation days per year based on tenure..."
}
```

#### 2. Ask with Sources (Answer + Source Documents)
```bash
curl -X POST http://localhost:8080/api/rag/ask-with-sources \
  -H "Content-Type: application/json" \
  -d '{
    "question": "How many vacation days do I get?",
    "topK": 3,
    "similarityThreshold": 0.7
  }'
```

**Response:**
```json
{
  "question": "How many vacation days do I get?",
  "answer": "You receive 15-25 days based on years of service...",
  "sources": [
    {
      "content": "Full-time employees are entitled to...",
      "metadata": {
        "filename": "vacation-policy.txt",
        "category": "HR"
      },
      "relevanceScore": 0.95
    }
  ],
  "totalSourcesFound": 3
}
```

#### 3. Ask with Metadata Filtering
```bash
# Only search HR documents
curl -X POST http://localhost:8080/api/rag/ask-filtered \
  -H "Content-Type: application/json" \
  -d '{
    "question": "What benefits are available?",
    "filter": "category == '\''HR'\''",
    "topK": 5
  }'
```

**Filter Examples:**
- `"category == 'HR'"` - Only HR documents
- `"type == 'policy'"` - Only policies
- `"department == 'IT'"` - Only IT documents

#### 4. Semantic Search (Find Similar Documents)
```bash
curl -X POST http://localhost:8080/api/rag/search \
  -H "Content-Type: application/json" \
  -d '{
    "query": "time off work",
    "topK": 5,
    "threshold": 0.6
  }'
```

**What is Semantic Search?**
- Searches by meaning, not just keywords
- "time off" matches "vacation", "PTO", "annual leave"
- Much better than keyword search!

#### 5. Multi-Question Query
```bash
curl -X POST http://localhost:8080/api/rag/multi-ask \
  -H "Content-Type: application/json" \
  -d '{
    "questions": [
      "What is the vacation policy?",
      "Can I work remotely?",
      "What health insurance is provided?"
    ]
  }'
```

#### 6. Get Example Questions
```bash
curl http://localhost:8080/api/rag/examples
```

---

## Testing Examples

### HR Policy Questions
```bash
# Vacation
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "How many vacation days do I get after 5 years?"}'

# Remote Work
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "Can I work from home full-time?"}'

# Health Insurance
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "What health insurance coverage do we have?"}'
```

### Technical Support
```bash
# Password Reset
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "How do I reset my password?"}'

# VPN Access
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "How do I connect to the VPN?"}'
```

### Product Pricing
```bash
# Pricing Plans
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "What are the pricing plans?"}'

# Enterprise Features
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "What features are in the Enterprise plan?"}'
```

### Semantic Search Examples
```bash
# These queries all find vacation policy!
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "annual leave allowance"}'

curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "PTO days"}'

curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "time off from work"}'
```

---

## Key Concepts

### 1. Embeddings
**Embeddings** = Numerical representation of text

```
"vacation policy" → [0.234, -0.891, 0.445, ..., -0.334]
                    (1536 numbers for text-embedding-3-small)
```

**Why?**
- Similar meanings → Similar vectors
- Enables semantic search
- Mathematical similarity comparison

### 2. Vector Store
Database optimized for storing and searching embeddings

**This Demo Uses:** SimpleVectorStore (in-memory)

**Production Options:**
- PostgreSQL + pgvector
- Pinecone (cloud)
- Weaviate (self-hosted)
- Redis (fast retrieval)

### 3. Chunking
Breaking documents into smaller pieces

```
Original (5000 tokens):
"Our company offers comprehensive health insurance..."

After Chunking:
Chunk 1 (800 tokens): "Our company offers comprehensive..."
Chunk 2 (800 tokens): "...insurance coverage includes..."
Chunk 3 (800 tokens): "...includes medical, dental, and vision..."
```

**Why Chunk?**
- Embeddings have size limits
- Better semantic matching
- More precise retrieval

**Our Settings:**
- Chunk size: 800 tokens
- Overlap: 100 tokens (maintains continuity)

### 4. Similarity Search
Finding documents closest to your query

```
Query: "How do I get time off?"
       ↓ (converted to embedding)
Search Vector Store
       ↓ (cosine similarity)
Top Results:
  1. Vacation Policy (score: 0.95)
  2. PTO Guidelines (score: 0.87)
  3. Leave Requests (score: 0.82)
```

---

## Configuration

### Embedding Model Options

In `application.yml`:
```yaml
spring:
  ai:
    openai:
      embedding:
        options:
          model: text-embedding-3-small  # Default: cost-effective
          # OR
          model: text-embedding-3-large  # Higher quality, more expensive
```

**text-embedding-3-small:**
- 1536 dimensions
- Good quality
- Lower cost
- **Recommended for most cases**

**text-embedding-3-large:**
- 3072 dimensions
- Higher quality
- Higher cost
- Use for critical applications

### Chunking Configuration

Modify in `DocumentIndexingService.java`:
```java
TokenTextSplitter splitter = new TokenTextSplitter(
    800,    // chunk size - adjust based on your documents
    100,    // overlap - 10-20% of chunk size
    5,      // min chunk size
    10000   // max chunk size
);
```

### Search Parameters

```java
// Get top 3 most relevant documents
SearchRequest.query(question).withTopK(3)

// Only return documents above 70% similarity
SearchRequest.query(question)
    .withTopK(5)
    .withSimilarityThreshold(0.7)
```

---

## Project Structure

```
spring-ai-section3/
├── src/main/java/com/example/springai/
│   ├── SpringAiSection3Application.java
│   ├── config/
│   │   └── RagConfig.java                    # Vector store setup
│   ├── controller/
│   │   ├── DocumentController.java           # Document indexing API
│   │   └── RagController.java                # RAG query API
│   ├── service/
│   │   ├── DocumentIndexingService.java      # Index documents
│   │   ├── RagService.java                   # RAG queries
│   │   └── DataInitializationService.java    # Load sample data
│   └── model/
│       ├── RagResponse.java                  # Response models
│       └── DocumentInfo.java
└── src/main/resources/
    └── application.yml                       # Configuration
```

---

## Best Practices

### 1. Chunk Size
```
Too Small (100 tokens):  ❌ Loses context
Too Large (5000 tokens): ❌ Dilutes relevance
Just Right (500-1000):   ✅ Balanced
```

### 2. Overlap
```
No overlap (0):          ❌ Misses context at boundaries
Good overlap (10-20%):   ✅ Maintains continuity
```

### 3. Similarity Threshold
```java
// Too strict: might miss relevant docs
.withSimilarityThreshold(0.9)  // ❌

// Too loose: includes irrelevant docs
.withSimilarityThreshold(0.3)  // ❌

// Good balance
.withSimilarityThreshold(0.7)  // ✅
```

### 4. Clear Instructions
```java
String prompt = """
    Answer based ONLY on the provided context.
    If the answer is not in the context, 
    say "I don't have information about that."
    Do not make up information.
    """;
```

---

## Common Use Cases

### 1. Customer Support Bot
```
Knowledge Base: FAQs, product docs, policies
Example: "How do I reset my password?"
Result: Step-by-step instructions from docs
```

### 2. Internal Knowledge Base
```
Knowledge Base: Company policies, procedures
Example: "What's the expense reimbursement process?"
Result: Official policy with exact steps
```

### 3. Product Assistant
```
Knowledge Base: Product docs, pricing, features
Example: "What's included in the Enterprise plan?"
Result: Detailed feature list with pricing
```

### 4. Code Documentation Helper
```
Knowledge Base: API docs, code examples
Example: "How do I authenticate API requests?"
Result: Code snippets + documentation
```

---

## Monitoring & Debugging

### Check What's Retrieved
```bash
# Look at server logs to see retrieved documents
tail -f logs/application.log | grep "Retrieved doc"
```

### Low Similarity Scores?
- Average score < 0.6 → Improve document quality
- No matches found → Add more relevant documents
- Wrong documents retrieved → Adjust chunking strategy

### Performance Metrics to Track
- Average similarity scores
- Questions with no good matches
- Most frequently asked questions
- Response times
- Number of indexed documents

---

## Troubleshooting

### Issue: "No relevant documents found"
**Solutions:**
1. Lower similarity threshold
2. Add more documents to knowledge base
3. Try different phrasing of question
4. Check if documents are actually indexed

### Issue: Wrong answers
**Solutions:**
1. Increase similarity threshold
2. Increase topK to get more context
3. Improve document quality
4. Add more specific documents

### Issue: Slow responses
**Solutions:**
1. Reduce topK (fewer documents to process)
2. Use text-embedding-3-small instead of large
3. Consider production vector store (PostgreSQL)
4. Add caching layer

### Issue: API key errors
```bash
# Check environment variable
echo $OPENAI_API_KEY

# Make sure it's set before running
export OPENAI_API_KEY=sk-your-key-here
mvn spring-boot:run
```

---

## Cost Considerations

### Embeddings Cost
- text-embedding-3-small: ~$0.00002 per 1K tokens
- text-embedding-3-large: ~$0.00013 per 1K tokens

### Example Costs
```
Index 100 documents (500K tokens):
- small model: ~$0.01
- large model: ~$0.07

1000 queries (avg 100 tokens each):
- Query embeddings: ~$0.002 (small)
- Chat completions: ~$0.02 (GPT-3.5)
Total: ~$0.022 per 1000 queries
```

**Cost Optimization:**
- Use text-embedding-3-small for most cases
- Index documents once, query many times
- Cache frequently asked questions
- Use GPT-3.5-turbo instead of GPT-4 when possible

---

## Production Considerations

### 1. Vector Store
Replace SimpleVectorStore with production-grade:
```java
// PostgreSQL + pgvector
@Bean
public VectorStore vectorStore(JdbcTemplate jdbcTemplate, 
                               EmbeddingModel embeddingModel) {
    return new PgVectorStore(jdbcTemplate, embeddingModel);
}
```

### 2. Persistence
- SimpleVectorStore: Saves to JSON file
- Production: Use database-backed vector store
- Regular backups of vector store data

### 3. Scaling
- Batch document indexing
- Async processing for large documents
- Load balancing for high traffic
- Caching layer for popular queries

### 4. Security
- Authenticate API endpoints
- Rate limiting
- Input validation
- Filter documents by user permissions

---

## Next Steps

After completing Section 3:
- ✅ Understand RAG fundamentals
- ✅ Work with embeddings and vector stores
- ✅ Index and search documents
- ✅ Perform semantic search
- ✅ Build knowledge-based assistants

Ready for **Section 4: Production Patterns**!

---

## Resources

- Spring AI Docs: https://docs.spring.io/spring-ai/reference/
- OpenAI Embeddings: https://platform.openai.com/docs/guides/embeddings
- Vector Databases: https://www.pinecone.io/learn/vector-database/

## License
MIT License - Free for learning and development
