# Spring AI - Section 1 Demo

## Overview
This is a complete Spring AI demo project for **Section 1: Introduction & Setup** of the Spring AI webinar.

## Prerequisites
- Java 17 or later
- Maven 3.6+
- OpenAI API Key

## Getting Started

### 1. Get OpenAI API Key
1. Visit: https://platform.openai.com/api-keys
2. Create account / Sign in
3. Create new API key
4. Copy the API key (starts with `sk-`)

### 2. Set Environment Variable

**Mac/Linux:**
```bash
export OPENAI_API_KEY=sk-your-api-key-here
```

**Windows (CMD):**
```cmd
set OPENAI_API_KEY=sk-your-api-key-here
```

**Windows (PowerShell):**
```powershell
$env:OPENAI_API_KEY="sk-your-api-key-here"
```

### 3. Build the Project
```bash
mvn clean install
```

### 4. Run the Application
```bash
mvn spring-boot:run
```

The application will start on http://localhost:8080

## API Endpoints

### 1. Health Check
```bash
curl http://localhost:8080/ai/health
```

### 2. Simple Chat (GET)
```bash
# Using --data-urlencode for automatic URL encoding
curl --get http://localhost:8080/ai/chat --data-urlencode "message=What is Spring AI?"

# Or with manual URL encoding
curl "http://localhost:8080/ai/chat?message=What%20is%20Spring%20AI?"
```

### 3. Simple Chat (POST - Recommended)
```bash
curl -X POST http://localhost:8080/ai/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "What is Spring AI?"}'
```

### 4. Technical Assistant
```bash
curl --get http://localhost:8080/ai/assistant \
  --data-urlencode "question=Explain microservices"
```

### 5. Creative Writing (High Temperature)
```bash
curl --get http://localhost:8080/ai/creative \
  --data-urlencode "topic=robots and humans"
```

### 6. Factual Responses (Low Temperature)
```bash
curl --get http://localhost:8080/ai/factual \
  --data-urlencode "question=What is the capital of France?"
```

### 7. Language Translator
```bash
curl --get http://localhost:8080/ai/translate \
  --data-urlencode "text=Hello World" \
  --data-urlencode "targetLanguage=Spanish"
```

### 8. Code Explainer
```bash
curl -X POST http://localhost:8080/ai/explain-code \
  -H "Content-Type: application/json" \
  -d '{
    "code": "public class Hello { public static void main(String[] args) { System.out.println(\"Hello\"); } }"
  }'
```

### 9. Text Summarizer
```bash
curl -X POST http://localhost:8080/ai/summarize \
  -H "Content-Type: application/json" \
  -d '{
    "text": "Spring AI is a framework that brings AI capabilities to Spring applications. It provides abstractions for integrating Large Language Models. The framework supports multiple AI providers with consistent APIs."
  }'
```

## Testing with Postman

Import these requests into Postman:

### GET Request Example
- URL: `http://localhost:8080/ai/chat?message=Hello`
- Method: GET

### POST Request Example
- URL: `http://localhost:8080/ai/chat`
- Method: POST
- Headers: `Content-Type: application/json`
- Body (raw JSON):
```json
{
  "message": "What is Spring AI?"
}
```

## Project Structure
```
spring-ai-section1/
├── pom.xml
├── README.md
├── TESTING.md
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── example/
        │           └── springai/
        │               ├── SpringAiDemoApplication.java
        │               └── controller/
        │                   └── SimpleAiController.java
        └── resources/
            └── application.yml
```

## Key Concepts Covered

### 1. ChatClient
The main interface for interacting with AI models:
```java
chatClient.prompt()
    .user("Your message")
    .call()
    .content();
```

### 2. System Messages
Set the AI's behavior and personality:
```java
chatClient.prompt()
    .system("You are a helpful assistant")
    .user("Your question")
    .call()
    .content();
```

### 3. Temperature Control
Control creativity vs. consistency:
- `0.0-0.3`: Factual, consistent
- `0.7`: Balanced (default)
- `0.9-2.0`: Creative, varied

### 4. Token Management
Control response length:
```java
.options(OpenAiChatOptions.builder()
    .withMaxTokens(300)
    .build())
```

## Configuration

### application.yml
```yaml
spring:
  ai:
    openai:
      api-key: ${OPENAI_API_KEY}
      chat:
        options:
          model: gpt-4
          temperature: 0.7
          max-tokens: 500
```

### Changing Models
- `gpt-4`: Most capable (slower, more expensive)
- `gpt-3.5-turbo`: Fast and cost-effective

## Troubleshooting

### Error: "API key not found"
Make sure you've set the OPENAI_API_KEY environment variable:
```bash
echo $OPENAI_API_KEY  # Mac/Linux
echo %OPENAI_API_KEY%  # Windows CMD
$env:OPENAI_API_KEY    # Windows PowerShell
```

### Error: "URL rejected: Malformed input"
Use `--data-urlencode` with curl or properly URL-encode spaces:
```bash
# Good
curl --get http://localhost:8080/ai/chat --data-urlencode "message=What is AI?"

# Also good
curl "http://localhost:8080/ai/chat?message=What%20is%20AI?"
```

### Error: "RestClientAutoConfiguration not present"
Make sure you're using Spring Boot 3.3.5 (not 4.0.0) as specified in pom.xml

## Cost Considerations

- GPT-4: ~$0.03 per 1K tokens (input) + $0.06 per 1K tokens (output)
- GPT-3.5-turbo: ~$0.0015 per 1K tokens (input) + $0.002 per 1K tokens (output)
- 1 token ≈ 4 characters in English

Start with `gpt-3.5-turbo` for development/testing!

## Next Steps

After completing Section 1, you'll be ready for:
- Section 2: Core Concepts (Prompt Templates, Structured Outputs)
- Section 3: Advanced Features (RAG, Vector Stores)
- Section 4: Production Patterns (Function Calling, Security)

## Resources

- Spring AI Documentation: https://docs.spring.io/spring-ai/reference/
- OpenAI API: https://platform.openai.com/docs
- Spring Boot: https://spring.io/projects/spring-boot

## License
MIT License - Free to use for learning and development
