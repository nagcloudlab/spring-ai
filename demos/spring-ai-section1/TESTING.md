# Testing Guide - Spring AI Section 1

## Quick Start Tests

### 1. Check if Application is Running
```bash
curl http://localhost:8080/ai/health
```

**Expected Response:**
```json
{
  "status": "UP",
  "message": "Spring AI is running"
}
```

---

## GET Endpoint Tests

### Basic Chat
```bash
# Simple question
curl --get http://localhost:8080/ai/chat \
  --data-urlencode "message=Hello"

# Technical question
curl --get http://localhost:8080/ai/chat \
  --data-urlencode "message=What is Java?"

# Multi-word question
curl --get http://localhost:8080/ai/chat \
  --data-urlencode "message=Explain object-oriented programming"
```

### Technical Assistant
```bash
# Programming question
curl --get http://localhost:8080/ai/assistant \
  --data-urlencode "question=What is dependency injection?"

# Architecture question
curl --get http://localhost:8080/ai/assistant \
  --data-urlencode "question=Explain microservices architecture"

# Best practices
curl --get http://localhost:8080/ai/assistant \
  --data-urlencode "question=What are SOLID principles?"
```

### Creative Writing
```bash
# Story generation
curl --get http://localhost:8080/ai/creative \
  --data-urlencode "topic=a robot learning to cook"

# Poem generation
curl --get http://localhost:8080/ai/creative \
  --data-urlencode "topic=artificial intelligence"
```

### Factual Queries
```bash
# Geography
curl --get http://localhost:8080/ai/factual \
  --data-urlencode "question=What is the capital of Japan?"

# History
curl --get http://localhost:8080/ai/factual \
  --data-urlencode "question=When did World War 2 end?"

# Science
curl --get http://localhost:8080/ai/factual \
  --data-urlencode "question=What is photosynthesis?"
```

### Language Translation
```bash
# English to Spanish
curl --get http://localhost:8080/ai/translate \
  --data-urlencode "text=Hello, how are you?" \
  --data-urlencode "targetLanguage=Spanish"

# English to French
curl --get http://localhost:8080/ai/translate \
  --data-urlencode "text=Good morning" \
  --data-urlencode "targetLanguage=French"

# English to German
curl --get http://localhost:8080/ai/translate \
  --data-urlencode "text=Thank you very much" \
  --data-urlencode "targetLanguage=German"
```

---

## POST Endpoint Tests

### Simple Chat (POST)
```bash
curl -X POST http://localhost:8080/ai/chat \
  -H "Content-Type: application/json" \
  -d '{
    "message": "What is Spring AI?"
  }'
```

### Code Explanation
```bash
# Explain Java code
curl -X POST http://localhost:8080/ai/explain-code \
  -H "Content-Type: application/json" \
  -d '{
    "code": "public class Calculator { public int add(int a, int b) { return a + b; } }"
  }'

# Explain Python code
curl -X POST http://localhost:8080/ai/explain-code \
  -H "Content-Type: application/json" \
  -d '{
    "code": "def fibonacci(n): return n if n <= 1 else fibonacci(n-1) + fibonacci(n-2)"
  }'

# Explain SQL query
curl -X POST http://localhost:8080/ai/explain-code \
  -H "Content-Type: application/json" \
  -d '{
    "code": "SELECT u.name, COUNT(o.id) FROM users u LEFT JOIN orders o ON u.id = o.user_id GROUP BY u.name"
  }'
```

### Text Summarization
```bash
# Summarize technical text
curl -X POST http://localhost:8080/ai/summarize \
  -H "Content-Type: application/json" \
  -d '{
    "text": "Microservices architecture is an approach to developing a single application as a suite of small services, each running in its own process and communicating with lightweight mechanisms. These services are built around business capabilities and independently deployable by fully automated deployment machinery. There is a bare minimum of centralized management of these services, which may be written in different programming languages and use different data storage technologies."
  }'

# Summarize article
curl -X POST http://localhost:8080/ai/summarize \
  -H "Content-Type: application/json" \
  -d '{
    "text": "Artificial Intelligence has transformed many industries. From healthcare to finance, AI systems are being deployed to automate tasks, provide insights, and improve decision-making. Machine learning algorithms can analyze vast amounts of data much faster than humans. Deep learning, a subset of machine learning, has been particularly successful in areas like image recognition and natural language processing. However, AI also raises important ethical questions about privacy, bias, and job displacement that society must address."
  }'
```

---

## Testing Different Temperature Settings

### Temperature = 0.1 (Very Consistent)
```bash
# Run this multiple times - responses will be nearly identical
curl --get http://localhost:8080/ai/factual \
  --data-urlencode "question=What is 2+2?"
```

### Temperature = 0.7 (Balanced)
```bash
# Run this multiple times - responses will vary slightly
curl --get http://localhost:8080/ai/chat \
  --data-urlencode "message=Tell me a fun fact"
```

### Temperature = 0.9 (Very Creative)
```bash
# Run this multiple times - responses will be very different
curl --get http://localhost:8080/ai/creative \
  --data-urlencode "topic=time travel"
```

---

## Browser Testing

Open your browser and visit:

```
http://localhost:8080/ai/health
http://localhost:8080/ai/chat?message=Hello
http://localhost:8080/ai/factual?question=What%20is%20Java?
```

---

## Postman Collection

### Setup
1. Open Postman
2. Create new Collection: "Spring AI Section 1"
3. Add the following requests:

### Request 1: Health Check
- Method: GET
- URL: `http://localhost:8080/ai/health`

### Request 2: Simple Chat (GET)
- Method: GET
- URL: `http://localhost:8080/ai/chat`
- Params:
  - Key: `message`, Value: `What is Spring AI?`

### Request 3: Simple Chat (POST)
- Method: POST
- URL: `http://localhost:8080/ai/chat`
- Headers: `Content-Type: application/json`
- Body (raw JSON):
```json
{
  "message": "Explain Spring Boot"
}
```

### Request 4: Translate
- Method: GET
- URL: `http://localhost:8080/ai/translate`
- Params:
  - Key: `text`, Value: `Hello World`
  - Key: `targetLanguage`, Value: `Spanish`

### Request 5: Explain Code
- Method: POST
- URL: `http://localhost:8080/ai/explain-code`
- Headers: `Content-Type: application/json`
- Body (raw JSON):
```json
{
  "code": "public static void main(String[] args) { System.out.println(\"Hello\"); }"
}
```

### Request 6: Summarize
- Method: POST
- URL: `http://localhost:8080/ai/summarize`
- Headers: `Content-Type: application/json`
- Body (raw JSON):
```json
{
  "text": "Your long text here..."
}
```

---

## Performance Testing

### Response Time Test
```bash
# Use time command to measure response time
time curl --get http://localhost:8080/ai/chat \
  --data-urlencode "message=What is AI?"
```

### Multiple Requests
```bash
# Send 5 requests in sequence
for i in {1..5}; do
  echo "Request $i:"
  curl --get http://localhost:8080/ai/chat \
    --data-urlencode "message=Count to $i"
  echo -e "\n---"
done
```

---

## Error Testing

### Missing Parameter
```bash
# Should return error
curl http://localhost:8080/ai/chat
```

### Invalid Endpoint
```bash
# Should return 404
curl http://localhost:8080/ai/invalid
```

### Empty Message
```bash
# Test with empty message
curl --get http://localhost:8080/ai/chat \
  --data-urlencode "message="
```

---

## Fun Examples to Try

### 1. Code Generation
```bash
curl -X POST http://localhost:8080/ai/chat \
  -H "Content-Type: application/json" \
  -d '{
    "message": "Write a Java method to check if a string is a palindrome"
  }'
```

### 2. Joke Generator
```bash
curl --get http://localhost:8080/ai/creative \
  --data-urlencode "topic=programming jokes"
```

### 3. Explain Like I'm 5
```bash
curl --get http://localhost:8080/ai/assistant \
  --data-urlencode "question=Explain quantum computing like I am 5 years old"
```

### 4. Recipe Creator
```bash
curl --get http://localhost:8080/ai/creative \
  --data-urlencode "topic=a unique pasta recipe"
```

### 5. Debug Helper
```bash
curl -X POST http://localhost:8080/ai/explain-code \
  -H "Content-Type: application/json" \
  -d '{
    "code": "for(int i=0; i<=10; i++) { if(i=5) { break; } }"
  }'
```

---

## Tips for Testing

1. **Use `--data-urlencode`** for GET requests with spaces
2. **Use POST** for longer inputs or when dealing with special characters
3. **Test multiple times** with creative endpoints to see variation
4. **Compare temperatures** by testing same prompt with different endpoints
5. **Monitor costs** - each request uses tokens and costs money

---

## Troubleshooting

### If you get connection errors:
```bash
# Check if application is running
curl http://localhost:8080/actuator/health 2>/dev/null || echo "Application not running"
```

### If responses are slow:
- Check your internet connection
- OpenAI API might be experiencing high load
- Try switching to gpt-3.5-turbo in application.yml

### If you get API key errors:
```bash
# Verify environment variable is set
echo $OPENAI_API_KEY
```

---

## Next Steps

Once you've tested all endpoints successfully:
1. Try modifying the system messages in the controller
2. Experiment with different temperature values
3. Create your own custom endpoints
4. Move on to Section 2: Core Concepts
