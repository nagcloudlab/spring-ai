# Spring AI - Section 2: Core Concepts

## Overview
Complete demonstration of Spring AI core concepts including ChatClient vs ChatModel, Prompt Templates, Structured Outputs, Error Handling, and Streaming Responses.

## Prerequisites
- Java 17 or later
- Maven 3.6+
- OpenAI API Key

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

## API Endpoints Overview

### 1. Comparison APIs (`/api/comparison`)
Compare ChatClient (high-level) vs ChatModel (low-level) approaches

### 2. Template APIs (`/api/templates`)
Demonstrate parameterized prompt templates

### 3. Structured Output APIs (`/api/structured`)
Return typed responses using Java Records

### 4. Error Handling APIs (`/api/error-handling`)
Demonstrate various error handling patterns

### 5. Streaming APIs (`/api/streaming`)
Real-time response streaming

---

## Detailed API Examples

## 1. Comparison APIs

### Compare ChatModel vs ChatClient
```bash
curl -X POST http://localhost:8080/api/comparison/compare \
  -H "Content-Type: application/json" \
  -d '{"message": "What is polymorphism?"}'
```

**Response includes:**
- Both ChatModel and ChatClient responses
- Execution time for each
- Recommendation on which to use

### Get Full Response with Metadata
```bash
curl -X POST http://localhost:8080/api/comparison/full-response \
  -H "Content-Type: application/json" \
  -d '{"message": "Explain inheritance"}'
```

**Response includes:**
- Content
- Model used
- Token usage (prompt, completion, total)
- Finish reason

---

## 2. Prompt Template APIs

### Simple Greeting
```bash
curl -X POST http://localhost:8080/api/templates/greet \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John",
    "language": "Spanish"
  }'
```

### Product Description
```bash
curl -X POST http://localhost:8080/api/templates/product-description \
  -H "Content-Type: application/json" \
  -d '{
    "productName": "Wireless Headphones",
    "category": "Electronics",
    "features": "Noise cancellation, 30-hour battery, Bluetooth 5.0",
    "price": 199.99
  }'
```

### Tailored Response (Based on User Level)
```bash
curl -X POST http://localhost:8080/api/templates/tailored-response \
  -H "Content-Type: application/json" \
  -d '{
    "query": "What is polymorphism?",
    "userLevel": "beginner"
  }'
```

Try with: `"userLevel": "intermediate"` or `"expert"`

### Explain Code with Focus
```bash
curl -X POST http://localhost:8080/api/templates/explain-code \
  -H "Content-Type: application/json" \
  -d '{
    "code": "public class Calculator { public int add(int a, int b) { return a + b; } }",
    "language": "Java",
    "focusArea": "design patterns"
  }'
```

### Translate Technical Term
```bash
curl -X POST http://localhost:8080/api/templates/translate-term \
  -H "Content-Type: application/json" \
  -d '{
    "term": "inheritance",
    "fromLanguage": "English",
    "toLanguage": "Spanish"
  }'
```

### Create Learning Path
```bash
curl -X POST http://localhost:8080/api/templates/learning-path \
  -H "Content-Type: application/json" \
  -d '{
    "topic": "Machine Learning",
    "timeframe": "3 months",
    "currentLevel": "beginner"
  }'
```

---

## 3. Structured Output APIs

### Sentiment Analysis
```bash
curl -X POST http://localhost:8080/api/structured/sentiment \
  -H "Content-Type: application/json" \
  -d '{
    "text": "I absolutely love this product! It exceeded all my expectations and the customer service was amazing."
  }'
```

**Returns:**
```json
{
  "sentiment": "positive",
  "confidence": 0.95,
  "explanation": "Strong positive language with superlatives",
  "keywords": ["love", "exceeded", "amazing"]
}
```

### Code Review
```bash
curl -X POST http://localhost:8080/api/structured/code-review \
  -H "Content-Type: application/json" \
  -d '{
    "code": "public class User { private String name; public void setName(String n) { name = n; } }",
    "language": "Java"
  }'
```

**Returns:**
```json
{
  "overallQuality": "fair",
  "rating": 6,
  "strengths": ["Simple and clear", "Follows naming conventions"],
  "improvements": ["Add getter method", "Use proper encapsulation", "Add validation"],
  "criticalIssues": [],
  "summary": "Basic implementation that needs improvements"
}
```

### Product Recommendation
```bash
curl -X POST http://localhost:8080/api/structured/recommend \
  -H "Content-Type: application/json" \
  -d '{
    "preferences": "Looking for noise-cancelling headphones for frequent air travel, comfortable for long flights",
    "budget": "$200-300"
  }'
```

**Returns:**
```json
{
  "productName": "Sony WH-1000XM5",
  "category": "Headphones",
  "priceRange": "$280-300",
  "reasons": ["Industry-leading noise cancellation", "30-hour battery life", "Comfortable for long wear", "Great for travel"],
  "confidenceScore": 92,
  "targetAudience": "Frequent travelers"
}
```

### Parse Resume
```bash
curl -X POST http://localhost:8080/api/structured/parse-resume \
  -H "Content-Type: application/json" \
  -d '{
    "resumeText": "John Doe\njohn.doe@email.com\nSenior Software Engineer with 8 years of experience\nSkills: Java, Python, Spring Boot, AWS\nPrevious roles: Senior Developer at TechCorp, Lead Engineer at StartupXYZ"
  }'
```

### Meeting Analysis
```bash
curl -X POST http://localhost:8080/api/structured/meeting-analysis \
  -H "Content-Type: application/json" \
  -d '{
    "notes": "Team discussed Q1 goals. Decision: Launch new feature by March 15. John will prepare technical spec by Friday. Sarah to coordinate with design team. High priority: Fix production bug reported by customer."
  }'
```

---

## 4. Error Handling APIs

### Safe Chat with Error Handling
```bash
curl -X POST http://localhost:8080/api/error-handling/safe-chat \
  -H "Content-Type: application/json" \
  -d '{"message": "What is Spring AI?"}'
```

### Chat with Auto-Retry
```bash
curl -X POST http://localhost:8080/api/error-handling/retry-chat \
  -H "Content-Type: application/json" \
  -d '{"message": "Explain microservices"}'
```

**Features:**
- Automatic retry (up to 3 attempts)
- Exponential backoff (1s, 2s, 4s)
- Logs all retry attempts

### Validated Chat
```bash
# Valid input
curl -X POST http://localhost:8080/api/error-handling/validated-chat \
  -H "Content-Type: application/json" \
  -d '{"message": "Hello"}'

# Invalid input (empty message)
curl -X POST http://localhost:8080/api/error-handling/validated-chat \
  -H "Content-Type: application/json" \
  -d '{"message": ""}'
```

### Chat with Fallback
```bash
curl -X POST http://localhost:8080/api/error-handling/fallback-chat \
  -H "Content-Type: application/json" \
  -d '{"message": "Hello"}'
```

### Chat with Timeout
```bash
curl -X POST http://localhost:8080/api/error-handling/timeout-chat \
  -H "Content-Type: application/json" \
  -d '{
    "message": "Explain quantum computing in detail",
    "timeoutSeconds": 10
  }'
```

### Circuit Breaker Pattern
```bash
curl -X POST http://localhost:8080/api/error-handling/circuit-breaker-chat \
  -H "Content-Type: application/json" \
  -d '{"message": "Hello"}'
```

**Features:**
- Opens circuit after 3 failures
- Prevents cascading failures
- Auto-resets after 1 minute

---

## 5. Streaming APIs

### Basic Streaming
```bash
# Use -N flag to disable buffering
curl -N "http://localhost:8080/api/streaming/stream?message=Write%20a%20story%20about%20robots"
```

### Stream with Progress
```bash
curl -N "http://localhost:8080/api/streaming/stream-progress?message=Explain%20quantum%20computing"
```

### Stream Story
```bash
curl -N "http://localhost:8080/api/streaming/stream-story?topic=time%20travel"
```

### Stream Code Generation
```bash
curl -N "http://localhost:8080/api/streaming/stream-code?requirement=binary%20search%20algorithm%20in%20Java"
```

### Stream with Timeout
```bash
curl -N "http://localhost:8080/api/streaming/stream-timeout?message=Hello&timeoutSeconds=10"
```

### Buffered Streaming
```bash
curl -N "http://localhost:8080/api/streaming/stream-buffered?message=Explain%20AI&bufferSize=5"
```

### Stream Multiple Responses (Batch)
```bash
curl -N -X POST http://localhost:8080/api/streaming/stream-batch \
  -H "Content-Type: application/json" \
  -d '{
    "questions": [
      "What is Java?",
      "What is Python?",
      "What is JavaScript?"
    ]
  }'
```

### Collect Stream (Non-Streaming for Comparison)
```bash
curl -X POST http://localhost:8080/api/streaming/collect \
  -H "Content-Type: application/json" \
  -d '{"message": "Write a short poem"}'
```

---

## Testing with Postman

### Import Collection
1. Create new Collection: "Spring AI Section 2"
2. Add requests from examples above
3. Set Environment Variable: `OPENAI_API_KEY`

### Example Request
- Method: POST
- URL: `http://localhost:8080/api/structured/sentiment`
- Headers: `Content-Type: application/json`
- Body (raw JSON):
```json
{
  "text": "This is amazing!"
}
```

---

## Key Concepts Demonstrated

### 1. ChatClient vs ChatModel
- **ChatModel**: Low-level, more control, more boilerplate
- **ChatClient**: High-level, cleaner, recommended

### 2. Prompt Templates
- Parameterized prompts
- Reusable templates
- Type-safe parameters
- Easy maintenance

### 3. Structured Outputs
- Java Records for response types
- Type-safe responses
- Automatic JSON parsing
- No manual parsing needed

### 4. Error Handling
- Try-catch patterns
- Automatic retry with @Retryable
- Input validation
- Fallback responses
- Circuit breaker pattern
- Detailed logging

### 5. Streaming
- Real-time responses
- Better UX for long responses
- Server-Sent Events (SSE)
- Progress indicators
- Buffering options

---

## Project Structure
```
spring-ai-section2/
├── src/main/java/com/example/springai/
│   ├── SpringAiSection2Application.java
│   ├── config/
│   │   └── ChatClientConfig.java
│   ├── controller/
│   │   ├── ComparisonController.java
│   │   ├── PromptTemplateController.java
│   │   ├── StructuredOutputController.java
│   │   ├── ErrorHandlingController.java
│   │   └── StreamingController.java
│   ├── service/
│   │   ├── ComparisonService.java
│   │   ├── PromptTemplateService.java
│   │   ├── StructuredOutputService.java
│   │   ├── ErrorHandlingService.java
│   │   └── StreamingService.java
│   ├── model/
│   │   ├── SentimentAnalysis.java
│   │   ├── CodeReview.java
│   │   ├── EmailResponse.java
│   │   └── ProductRecommendation.java
│   └── exception/
│       └── AiServiceException.java
└── src/main/resources/
    └── application.yml
```

---

## Troubleshooting

### API Key Issues
```bash
# Check if environment variable is set
echo $OPENAI_API_KEY
```

### Streaming Not Working
- Use `curl -N` (capital N) to disable buffering
- Or use browser dev tools to see Server-Sent Events

### Timeout Errors
- Increase timeout in request
- Check internet connection
- OpenAI API might be slow

### JSON Parsing Errors
- Check if response is valid JSON
- AI might return markdown or plain text
- Use error handling endpoints to see better error messages

---

## Best Practices

1. **Use ChatClient** for most cases (cleaner, more maintainable)
2. **Always use prompt templates** (reusable, testable)
3. **Structure outputs** when possible (type-safe, easier to work with)
4. **Implement error handling** (retry, fallback, validation)
5. **Use streaming** for long responses (better UX)
6. **Log everything** (helps debugging)
7. **Set timeouts** (prevent hanging requests)
8. **Validate inputs** (security and reliability)

---

## Cost Considerations

- **GPT-4**: More expensive, better quality
- **GPT-3.5-turbo**: Cheaper, faster, good for most cases
- Monitor token usage in logs
- Use max_tokens to control costs
- Consider caching for repeated queries

---

## Next Steps

After completing Section 2:
- ✅ Understand ChatClient vs ChatModel
- ✅ Create reusable prompt templates
- ✅ Work with structured outputs
- ✅ Handle errors gracefully
- ✅ Implement streaming responses

Ready for **Section 3: Advanced Features (RAG, Vector Stores)**!

---

## Resources

- Spring AI Docs: https://docs.spring.io/spring-ai/reference/
- OpenAI API: https://platform.openai.com/docs
- Spring Retry: https://docs.spring.io/spring-retry/docs/current/reference/html/

## License
MIT License - Free for learning and development
