# Testing Guide - Spring AI Section 2

## Quick Tests

### 1. Health Check
```bash
curl http://localhost:8080/actuator/health
```

---

## Testing Each Component

## 1. ChatClient vs ChatModel Comparison

### Compare Both Approaches
```bash
curl -X POST http://localhost:8080/api/comparison/compare \
  -H "Content-Type: application/json" \
  -d '{"message": "What are design patterns?"}'
```

**What to observe:**
- Both approaches return same/similar content
- Execution times are comparable
- Recommendation suggests ChatClient

### Get Metadata
```bash
curl -X POST http://localhost:8080/api/comparison/full-response \
  -H "Content-Type: application/json" \
  -d '{"message": "Explain REST API"}'
```

**What to observe:**
- Token usage details
- Model information
- Finish reason

---

## 2. Prompt Templates

### Test 1: Simple Greeting
```bash
curl -X POST http://localhost:8080/api/templates/greet \
  -H "Content-Type: application/json" \
  -d '{"name": "Maria", "language": "French"}'
```

**Expected:** Personalized French greeting

### Test 2: Product Description
```bash
curl -X POST http://localhost:8080/api/templates/product-description \
  -H "Content-Type: application/json" \
  -d '{
    "productName": "Smart Watch Pro",
    "category": "Wearables",
    "features": "Heart rate monitor, GPS, waterproof, 7-day battery",
    "price": 299.99
  }'
```

**Expected:** Compelling marketing copy

### Test 3: Level-Based Response
```bash
# Beginner
curl -X POST http://localhost:8080/api/templates/tailored-response \
  -H "Content-Type: application/json" \
  -d '{"query": "What is recursion?", "userLevel": "beginner"}'

# Expert
curl -X POST http://localhost:8080/api/templates/tailored-response \
  -H "Content-Type: application/json" \
  -d '{"query": "What is recursion?", "userLevel": "expert"}'
```

**Expected:** Different complexity levels

### Test 4: Code Explanation
```bash
curl -X POST http://localhost:8080/api/templates/explain-code \
  -H "Content-Type: application/json" \
  -d '{
    "code": "function quickSort(arr) { if (arr.length <= 1) return arr; const pivot = arr[0]; const left = arr.slice(1).filter(x => x < pivot); const right = arr.slice(1).filter(x => x >= pivot); return [...quickSort(left), pivot, ...quickSort(right)]; }",
    "language": "JavaScript",
    "focusArea": "time complexity"
  }'
```

**Expected:** Detailed explanation focusing on time complexity

### Test 5: Learning Path
```bash
curl -X POST http://localhost:8080/api/templates/learning-path \
  -H "Content-Type: application/json" \
  -d '{
    "topic": "Docker and Kubernetes",
    "timeframe": "2 months",
    "currentLevel": "intermediate"
  }'
```

**Expected:** Week-by-week learning plan

---

## 3. Structured Outputs

### Test 1: Sentiment Analysis
```bash
# Positive
curl -X POST http://localhost:8080/api/structured/sentiment \
  -H "Content-Type: application/json" \
  -d '{"text": "This is the best product I have ever purchased! Absolutely love it!"}'

# Negative
curl -X POST http://localhost:8080/api/structured/sentiment \
  -H "Content-Type: application/json" \
  -d '{"text": "Terrible experience. Would not recommend to anyone. Complete waste of money."}'

# Neutral
curl -X POST http://localhost:8080/api/structured/sentiment \
  -H "Content-Type: application/json" \
  -d '{"text": "The product works as described. Nothing special but does the job."}'
```

**Expected:** JSON with sentiment, confidence, explanation, keywords

### Test 2: Code Review
```bash
# Good code
curl -X POST http://localhost:8080/api/structured/code-review \
  -H "Content-Type: application/json" \
  -d '{
    "code": "public class Calculator { private static final Logger log = LoggerFactory.getLogger(Calculator.class); public int add(int a, int b) { if (a > Integer.MAX_VALUE - b) { throw new ArithmeticException(\"Integer overflow\"); } return a + b; } }",
    "language": "Java"
  }'

# Poor code
curl -X POST http://localhost:8080/api/structured/code-review \
  -H "Content-Type: application/json" \
  -d '{
    "code": "public class Test { public static void main(String[] args) { int x = 5; int y = 0; int z = x / y; System.out.println(z); } }",
    "language": "Java"
  }'
```

**Expected:** Different ratings and feedback

### Test 3: Product Recommendation
```bash
# Budget laptop
curl -X POST http://localhost:8080/api/structured/recommend \
  -H "Content-Type: application/json" \
  -d '{
    "preferences": "Need a laptop for programming and light gaming, prefer good keyboard",
    "budget": "$800-1000"
  }'

# Premium laptop
curl -X POST http://localhost:8080/api/structured/recommend \
  -H "Content-Type: application/json" \
  -d '{
    "preferences": "Professional video editing, need powerful GPU and lots of RAM",
    "budget": "$2500-3000"
  }'
```

**Expected:** Specific product recommendations with reasons

### Test 4: Resume Parsing
```bash
curl -X POST http://localhost:8080/api/structured/parse-resume \
  -H "Content-Type: application/json" \
  -d '{
    "resumeText": "Sarah Johnson\nsarah.j@email.com\n\nSenior Full Stack Developer\n\n10+ years of experience in web development\n\nTechnical Skills:\n- Languages: Java, Python, JavaScript, TypeScript\n- Frameworks: Spring Boot, React, Node.js\n- Cloud: AWS, Azure\n- Databases: PostgreSQL, MongoDB\n\nProfessional Experience:\n\nLead Developer at TechCorp (2020-Present)\n- Led team of 5 developers\n- Architected microservices platform\n\nSenior Developer at StartupXYZ (2018-2020)\n- Built e-commerce platform\n- Implemented CI/CD pipeline"
  }'
```

**Expected:** Structured extraction of name, email, skills, experience

### Test 5: Meeting Analysis
```bash
curl -X POST http://localhost:8080/api/structured/meeting-analysis \
  -H "Content-Type: application/json" \
  -d '{
    "notes": "Product Planning Meeting - Jan 15, 2025\n\nAttendees: John (PM), Sarah (Dev Lead), Mike (Designer)\n\nDecisions:\n1. Launch new dashboard feature by Feb 15\n2. Use React for frontend implementation\n3. Monthly user feedback sessions starting February\n\nAction Items:\n- John: Prepare PRD by Jan 20 (HIGH PRIORITY)\n- Sarah: Technical architecture doc by Jan 25\n- Mike: UI mockups by Jan 22\n- Sarah: Set up development environment\n\nNext meeting: Jan 22 to review mockups"
  }'
```

**Expected:** Structured action items with assignees and priorities

---

## 4. Error Handling

### Test 1: Safe Chat (Normal)
```bash
curl -X POST http://localhost:8080/api/error-handling/safe-chat \
  -H "Content-Type: application/json" \
  -d '{"message": "Hello, how are you?"}'
```

**Expected:** Normal response

### Test 2: Validated Chat (Empty Input)
```bash
curl -X POST http://localhost:8080/api/error-handling/validated-chat \
  -H "Content-Type: application/json" \
  -d '{"message": ""}'
```

**Expected:** 400 Bad Request with validation error

### Test 3: Validated Chat (Too Long)
```bash
# Create a very long message (>4000 chars)
curl -X POST http://localhost:8080/api/error-handling/validated-chat \
  -H "Content-Type: application/json" \
  -d "{\"message\": \"$(printf 'a%.0s' {1..5000})\"}"
```

**Expected:** 400 Bad Request - message too long

### Test 4: Retry Chat
```bash
# This should work normally but will retry on failure
curl -X POST http://localhost:8080/api/error-handling/retry-chat \
  -H "Content-Type: application/json" \
  -d '{"message": "Explain Docker"}'
```

**Check logs:** You'll see retry attempts if any failures occur

### Test 5: Fallback Chat
```bash
curl -X POST http://localhost:8080/api/error-handling/fallback-chat \
  -H "Content-Type: application/json" \
  -d '{"message": "What is Kubernetes?"}'
```

**Expected:** Either normal response or fallback message

### Test 6: Circuit Breaker
```bash
# Make multiple rapid requests
for i in {1..5}; do
  curl -X POST http://localhost:8080/api/error-handling/circuit-breaker-chat \
    -H "Content-Type: application/json" \
    -d '{"message": "Hello"}' &
done
wait
```

**Expected:** After 3 failures, circuit opens

---

## 5. Streaming

### Test 1: Basic Streaming
```bash
curl -N "http://localhost:8080/api/streaming/stream?message=Write%20a%20short%20story%20about%20a%20robot"
```

**Expected:** Text appears word-by-word

### Test 2: Stream Story
```bash
curl -N "http://localhost:8080/api/streaming/stream-story?topic=space%20exploration"
```

**Expected:** Creative story streamed in real-time

### Test 3: Stream Code
```bash
curl -N "http://localhost:8080/api/streaming/stream-code?requirement=implement%20a%20linked%20list%20in%20Java"
```

**Expected:** Code generated incrementally

### Test 4: Batch Streaming
```bash
curl -N -X POST http://localhost:8080/api/streaming/stream-batch \
  -H "Content-Type: application/json" \
  -d '{
    "questions": [
      "What is Spring Boot?",
      "What is Docker?",
      "What is Kubernetes?"
    ]
  }'
```

**Expected:** Three responses streamed sequentially

### Test 5: Compare Streaming vs Non-Streaming
```bash
# Non-streaming (collect)
time curl -X POST http://localhost:8080/api/streaming/collect \
  -H "Content-Type: application/json" \
  -d '{"message": "Write a detailed explanation of microservices architecture"}'

# Streaming
time curl -N "http://localhost:8080/api/streaming/stream?message=Write%20a%20detailed%20explanation%20of%20microservices%20architecture"
```

**Expected:** Streaming shows output immediately

---

## Browser Testing

### Streaming in Browser
Open browser and navigate to:
```
http://localhost:8080/api/streaming/stream?message=Write%20a%20poem%20about%20coding
```

Use browser dev tools (F12) → Network tab → Click the request → Response tab to see Server-Sent Events

---

## Load Testing

### Simple Load Test
```bash
# Send 10 concurrent requests
for i in {1..10}; do
  curl -X POST http://localhost:8080/api/templates/greet \
    -H "Content-Type: application/json" \
    -d "{\"name\": \"User$i\", \"language\": \"English\"}" &
done
wait
```

### Monitor Retry Logic
```bash
# Check logs for retry attempts
tail -f logs/application.log | grep -i retry
```

---

## Performance Testing

### Measure Response Times
```bash
# Structured output
time curl -X POST http://localhost:8080/api/structured/sentiment \
  -H "Content-Type: application/json" \
  -d '{"text": "This is great!"}'

# Prompt template
time curl -X POST http://localhost:8080/api/templates/greet \
  -H "Content-Type: application/json" \
  -d '{"name": "Test", "language": "English"}'
```

---

## Debugging Tips

### 1. Check Logs
```bash
tail -f logs/application.log
```

### 2. Enable Debug Logging
Add to application.yml:
```yaml
logging:
  level:
    com.example.springai: DEBUG
```

### 3. Test API Key
```bash
curl -X POST http://localhost:8080/api/comparison/compare \
  -H "Content-Type: application/json" \
  -d '{"message": "test"}'
```

If you get auth errors, check `OPENAI_API_KEY`

---

## Common Issues

### Issue: "API key not found"
**Solution:**
```bash
export OPENAI_API_KEY=sk-your-key-here
mvn spring-boot:run
```

### Issue: Streaming not showing in real-time
**Solution:** Use `curl -N` flag (capital N)

### Issue: JSON parsing errors
**Solution:** Check that AI returned valid JSON. Use error handling endpoints.

### Issue: Timeout errors
**Solution:** 
- Increase timeout in request
- Try simpler queries
- Check internet connection

---

## Success Criteria

✅ All comparison endpoints work  
✅ Template parameters are properly substituted  
✅ Structured outputs return valid JSON  
✅ Error handling catches and handles errors gracefully  
✅ Streaming shows real-time output  
✅ Retry logic works on failures  
✅ Validation catches invalid inputs  

---

## Next Steps

Once all tests pass:
1. Experiment with different prompts
2. Modify temperature and max_tokens
3. Create your own templates
4. Define custom structured outputs
5. Ready for Section 3: Advanced Features!
