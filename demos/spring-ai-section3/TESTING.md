# Testing Guide - Spring AI Section 3: RAG & Vector Stores

## Quick Start Tests

### 1. Health Check
```bash
curl http://localhost:8080/api/documents/health
```

**Expected Response:**
```json
{
  "status": "UP",
  "indexedDocuments": 5,
  "totalChunks": 42
}
```

### 2. Get All Documents
```bash
curl http://localhost:8080/api/documents
```

---

## Testing RAG Queries

### Test 1: Simple Vacation Policy Query
```bash
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "What is the vacation policy?"}'
```

**Expected:** Detailed explanation of vacation days (15-25 based on tenure)

### Test 2: Vacation Days After Specific Years
```bash
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "How many vacation days do I get after 5 years of service?"}'
```

**Expected:** "20 days per year"

### Test 3: Carryover Question
```bash
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "Can I carry over unused vacation days?"}'
```

**Expected:** "Yes, up to 5 days"

### Test 4: Remote Work Policy
```bash
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "Can I work remotely?"}'
```

**Expected:** Hybrid policy (2-3 days remote, 2 days in office)

### Test 5: Full Remote Work
```bash
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "Can I work from home full-time?"}'
```

**Expected:** "With manager approval for special circumstances"

---

## Testing with Sources

### Test 6: Ask with Sources
```bash
curl -X POST http://localhost:8080/api/rag/ask-with-sources \
  -H "Content-Type: application/json" \
  -d '{
    "question": "What health insurance is provided?",
    "topK": 3,
    "similarityThreshold": 0.7
  }'
```

**Expected:**
- Answer about health insurance
- Source documents with metadata
- Relevance scores

**Verify:**
- `sources` array has items
- `metadata` includes filename
- `relevanceScore` > 0.7

### Test 7: Lower Similarity Threshold
```bash
curl -X POST http://localhost:8080/api/rag/ask-with-sources \
  -H "Content-Type: application/json" \
  -d '{
    "question": "What is the dress code?",
    "topK": 5,
    "similarityThreshold": 0.5
  }'
```

**Compare:** More sources with lower threshold

### Test 8: High Similarity Threshold
```bash
curl -X POST http://localhost:8080/api/rag/ask-with-sources \
  -H "Content-Type: application/json" \
  -d '{
    "question": "What is the dress code?",
    "topK": 5,
    "similarityThreshold": 0.9
  }'
```

**Compare:** Fewer (but more relevant) sources

---

## Testing Semantic Search

### Test 9: Exact Keywords
```bash
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "vacation policy"}'
```

### Test 10: Synonyms - "Time Off"
```bash
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "time off from work"}'
```

**Verify:** Should find vacation policy!

### Test 11: Synonyms - "Annual Leave"
```bash
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "annual leave allowance"}'
```

**Verify:** Should find vacation policy!

### Test 12: Synonyms - "PTO"
```bash
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "PTO days"}'
```

**Verify:** Should find vacation policy!

**Key Point:** All these different phrasings should retrieve the same vacation policy document. That's the power of semantic search!

---

## Testing Metadata Filtering

### Test 13: Filter by Category - HR Only
```bash
curl -X POST http://localhost:8080/api/rag/ask-filtered \
  -H "Content-Type: application/json" \
  -d '{
    "question": "What policies are available?",
    "filter": "category == '\''HR'\''",
    "topK": 5
  }'
```

**Expected:** Only HR documents (vacation, remote work, health insurance)

### Test 14: Filter by Type - Policies Only
```bash
curl -X POST http://localhost:8080/api/rag/ask-filtered \
  -H "Content-Type: application/json" \
  -d '{
    "question": "What information is available?",
    "filter": "type == '\''policy'\''",
    "topK": 5
  }'
```

**Expected:** Only policy documents

### Test 15: Filter by Type - FAQs Only
```bash
curl -X POST http://localhost:8080/api/rag/ask-filtered \
  -H "Content-Type: application/json" \
  -d '{
    "question": "password reset",
    "filter": "type == '\''faq'\''",
    "topK": 5
  }'
```

**Expected:** Only FAQ documents

---

## Testing Technical Support

### Test 16: Password Reset
```bash
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "How do I reset my password?"}'
```

**Expected:** Instructions about forgot password link and IT support

### Test 17: VPN Access
```bash
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "How do I access the VPN?"}'
```

**Expected:** Download VPN client, login instructions

### Test 18: Software Licenses
```bash
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "What software is available to employees?"}'
```

**Expected:** Office 365, Slack, Zoom, plus request process

---

## Testing Product Questions

### Test 19: Pricing Plans
```bash
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "What are the pricing plans?"}'
```

**Expected:** Enterprise ($299), Professional ($99), Starter ($29)

### Test 20: Enterprise Features
```bash
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "What features are in the Enterprise plan?"}'
```

**Expected:** Unlimited storage, 24/7 support, custom integrations, etc.

### Test 21: Starter Plan
```bash
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "What is included in the Starter plan?"}'
```

**Expected:** 100GB storage, basic analytics, community support

---

## Testing Semantic Search API

### Test 22: Direct Semantic Search
```bash
curl -X POST http://localhost:8080/api/rag/search \
  -H "Content-Type: application/json" \
  -d '{
    "query": "benefits and insurance",
    "topK": 3,
    "threshold": 0.6
  }'
```

**Expected:** 
- List of matching documents
- Each with content and metadata
- No generated answer (just search results)

### Test 23: Broad Search
```bash
curl -X POST http://localhost:8080/api/rag/search \
  -H "Content-Type: application/json" \
  -d '{
    "query": "employee",
    "topK": 10,
    "threshold": 0.5
  }'
```

**Expected:** Multiple documents mentioning employees

---

## Testing Multi-Query

### Test 24: Multiple Related Questions
```bash
curl -X POST http://localhost:8080/api/rag/multi-ask \
  -H "Content-Type: application/json" \
  -d '{
    "questions": [
      "What is the vacation policy?",
      "Can I work remotely?",
      "What health insurance is provided?",
      "How do I reset my password?"
    ]
  }'
```

**Expected:** Array of questions with answers

**Verify:**
- All 4 questions answered
- Each answer relevant to its question
- Responses are different

---

## Testing Edge Cases

### Test 25: Question Not in Knowledge Base
```bash
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "What is the quantum physics theory?"}'
```

**Expected:** "I don't have information about that in my knowledge base."

### Test 26: Vague Question
```bash
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "Tell me about stuff"}'
```

**Expected:** Either no relevant docs or generic response

### Test 27: Empty Question
```bash
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": ""}'
```

**Expected:** Error or "I don't have information"

---

## Testing Document Indexing

### Test 28: Index New Text Document
```bash
curl -X POST http://localhost:8080/api/documents/text \
  -H "Content-Type: application/json" \
  -d '{
    "content": "PARKING POLICY\n\nFree parking is available in lots A, B, and C. Employees must register their vehicles with security. Visitor parking is available in lot D. Electric vehicle charging stations are in lot A.",
    "filename": "parking-policy.txt",
    "metadata": {
      "category": "Facilities",
      "type": "policy",
      "department": "Operations"
    }
  }'
```

**Then test retrieval:**
```bash
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "Where can I park?"}'
```

**Expected:** Information about lots A, B, C

### Test 29: Index New FAQs
```bash
curl -X POST http://localhost:8080/api/documents/faqs \
  -H "Content-Type: application/json" \
  -d '{
    "faqs": [
      {
        "question": "When is payday?",
        "answer": "Employees are paid bi-weekly on Fridays.",
        "category": "Payroll"
      },
      {
        "question": "How do I update my direct deposit?",
        "answer": "Log into the payroll system and update your banking information under Profile > Payment Settings.",
        "category": "Payroll"
      }
    ],
    "metadata": {
      "department": "Finance",
      "type": "faq"
    }
  }'
```

**Then test retrieval:**
```bash
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "When do I get paid?"}'
```

**Expected:** "Bi-weekly on Fridays"

---

## Testing topK Parameter

### Test 30: topK = 1
```bash
curl -X POST http://localhost:8080/api/rag/ask-with-sources \
  -H "Content-Type: application/json" \
  -d '{
    "question": "What policies are available?",
    "topK": 1,
    "similarityThreshold": 0.5
  }'
```

**Expected:** Only 1 source document

### Test 31: topK = 5
```bash
curl -X POST http://localhost:8080/api/rag/ask-with-sources \
  -H "Content-Type: application/json" \
  -d '{
    "question": "What policies are available?",
    "topK": 5,
    "similarityThreshold": 0.5
  }'
```

**Expected:** Up to 5 source documents

**Compare:** More sources = more context = potentially better answer

---

## Testing Example Endpoints

### Test 32: Get Example Questions
```bash
curl http://localhost:8080/api/rag/examples
```

**Expected:** Categorized list of example questions

**Try the examples:**
```bash
# Pick an example and test it
curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "How do I submit an expense report?"}'
```

---

## Performance Testing

### Test 33: Response Time
```bash
time curl -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "What is the vacation policy?"}'
```

**Measure:**
- Total response time
- Should be < 3 seconds typically

### Test 34: Multiple Concurrent Requests
```bash
# Send 5 requests simultaneously
for i in {1..5}; do
  curl -X POST http://localhost:8080/api/rag/ask \
    -H "Content-Type: application/json" \
    -d '{"question": "What is the vacation policy?"}' &
done
wait
```

---

## Debugging Tips

### View Server Logs
```bash
# Watch logs in real-time
tail -f logs/application.log

# Filter for RAG queries
tail -f logs/application.log | grep "RAG query"

# Filter for document retrieval
tail -f logs/application.log | grep "Retrieved doc"
```

### Check Similarity Scores
```bash
# Enable DEBUG logging in application.yml
logging:
  level:
    com.example.springai: DEBUG
```

**Then check logs for:**
- Similarity scores
- Number of documents retrieved
- Document metadata

---

## Success Criteria

✅ All sample questions return relevant answers  
✅ Semantic search finds documents with synonyms  
✅ Sources include correct metadata  
✅ Relevance scores are reasonable (> 0.6 for good matches)  
✅ Filtering works correctly  
✅ Questions outside knowledge base handled gracefully  
✅ New documents can be indexed and searched  
✅ Multiple queries work correctly  
✅ Response times are acceptable (< 3s)  

---

## Common Issues

### Issue: "No relevant documents found"
**Cause:** Similarity threshold too high or missing documents
**Solution:**
```bash
# Try lower threshold
curl -X POST http://localhost:8080/api/rag/ask-with-sources \
  -H "Content-Type: application/json" \
  -d '{
    "question": "your question",
    "topK": 5,
    "similarityThreshold": 0.5
  }'
```

### Issue: Wrong answer
**Cause:** Retrieved wrong documents or insufficient context
**Solution:**
- Check what documents were retrieved (logs)
- Increase topK for more context
- Improve document quality
- Add more specific documents

### Issue: Slow responses
**Cause:** Too many documents to process
**Solution:**
- Reduce topK
- Increase similarity threshold
- Use text-embedding-3-small

### Issue: API key errors
```bash
# Verify API key is set
echo $OPENAI_API_KEY

# Set and restart
export OPENAI_API_KEY=sk-your-key-here
mvn spring-boot:run
```

---

## Next Steps

Once all tests pass:
1. Try your own questions
2. Index your own documents
3. Experiment with parameters (topK, threshold)
4. Try different filtering options
5. Build your own knowledge base
6. Ready for Section 4: Production Patterns!

---

## Quick Test Suite

Run all basic tests:
```bash
#!/bin/bash

echo "1. Health check"
curl -s http://localhost:8080/api/documents/health | jq

echo "\n2. Vacation policy"
curl -s -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "What is the vacation policy?"}' | jq

echo "\n3. Remote work"
curl -s -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "Can I work remotely?"}' | jq

echo "\n4. Password reset"
curl -s -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "How do I reset my password?"}' | jq

echo "\n5. Pricing"
curl -s -X POST http://localhost:8080/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "What are the pricing plans?"}' | jq

echo "\nAll tests complete!"
```

Save this as `test-suite.sh`, make it executable, and run it!
