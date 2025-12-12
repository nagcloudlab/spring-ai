# Spring AI - Section 4: Production Patterns

## Overview
Complete implementation of production-ready Spring AI patterns including function calling, security, cost management, observability, and deployment strategies.

## 🎯 What You'll Learn

### 1. **Function Calling** 🔧
- Enable AI to call your functions and APIs
- Weather service, stock prices, calculations, email sending
- Real-time data integration

### 2. **Security** 🔐
- Input validation and sanitization
- Prompt injection defense
- Rate limiting (10 requests/minute)
- API key management

### 3. **Cost Management** 💰
- Token usage tracking
- Cost monitoring ($0.03-$0.06 per 1K tokens)
- Response caching (save API calls)
- Optimization strategies

### 4. **Observability** 📊
- Comprehensive metrics (Micrometer)
- Distributed tracing (Zipkin)
- Health checks
- Prometheus integration

### 5. **Deployment** 🚀
- Docker containerization
- Kubernetes manifests
- Docker Compose setup

---

## Prerequisites
- Java 17 or later
- Maven 3.6+
- OpenAI API Key
- Docker (optional, for containerization)

---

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

### 3. Test Function Calling
```bash
curl -X POST http://localhost:8080/api/functions/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "What is the weather in New York?"}'
```

**Response:**
```json
{
  "question": "What is the weather in New York?",
  "answer": "The current weather in New York is 72°F and Sunny..."
}
```

---

## 🔧 Feature 1: Function Calling

### What is Function Calling?

**Function calling** allows AI to execute your functions and integrate with real systems.

### Without Function Calling ❌
```
User: "What's the weather?"
AI: "I don't have access to real-time weather data."
```

### With Function Calling ✅
```
User: "What's the weather in San Francisco?"
AI: [Calls getWeather("San Francisco")]
AI: "It's 68°F and Sunny in San Francisco"
```

### Available Functions

#### 1. Weather Service
```bash
curl -X POST http://localhost:8080/api/functions/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "How is the weather in Seattle?"}'
```

#### 2. Stock Prices
```bash
curl -X POST http://localhost:8080/api/functions/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "What is the price of Apple stock?"}'
```

#### 3. Calculator
```bash
curl -X POST http://localhost:8080/api/functions/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "What is 125 times 47?"}'
```

#### 4. Email Sending
```bash
curl -X POST http://localhost:8080/api/functions/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "Send an email to john@example.com about the meeting"}'
```

### Get Function Examples
```bash
curl http://localhost:8080/api/functions/examples
```

---

## 🔐 Feature 2: Security

### Input Validation

**Protects against:**
- Prompt injection attacks
- Malicious input
- Excessive length
- Special character abuse

#### Test Secure Query
```bash
curl -X POST http://localhost:8080/api/security/secure-query \
  -H "Content-Type: application/json" \
  -d '{"question": "What is artificial intelligence?"}'
```

#### Test Validation (Should Block)
```bash
# Prompt injection attempt
curl -X POST http://localhost:8080/api/security/test-validation \
  -H "Content-Type: application/json" \
  -d '{"testCase": "prompt-injection"}'

# Response: BLOCKED (correct)
```

### Rate Limiting

**Limit:** 10 requests per minute per user

```bash
# First request
curl -X POST http://localhost:8080/api/security/rate-limited \
  -H "Content-Type: application/json" \
  -d '{"userId": "user123", "question": "What is AI?"}'

# Response includes rate limit info:
{
  "rateLimit": {
    "limit": 10,
    "remaining": 9,
    "resetIn": "1 minute"
  }
}
```

#### Check Rate Limit Status
```bash
curl "http://localhost:8080/api/security/rate-limit-status?userId=user123"
```

#### Exceed Rate Limit
```bash
# Make 11 requests rapidly
for i in {1..11}; do
  curl -X POST http://localhost:8080/api/security/rate-limited \
    -H "Content-Type: application/json" \
    -d "{\"userId\": \"user123\", \"question\": \"Test $i\"}"
  echo ""
done

# 11th request: HTTP 429 Too Many Requests
```

### Security Features Implemented

✅ **Input Validation**
- Length limits (1-4000 characters)
- Blocked patterns (prompt injection)
- Special character detection

✅ **Sanitization**
- Remove control characters
- Normalize whitespace
- Clean input

✅ **Prompt Injection Defense**
- Clear delimiters
- Explicit instructions
- Treat user input as data

✅ **Rate Limiting**
- 10 requests per minute per user
- Automatic reset
- Graceful error messages

---

## 💰 Feature 3: Cost Management

### Token Usage Tracking

**Every request tracks:**
- Prompt tokens
- Completion tokens
- Total cost (GPT-4 pricing)

#### Query with Cost Tracking
```bash
curl -X POST http://localhost:8080/api/cost/tracked-query \
  -H "Content-Type: application/json" \
  -d '{"question": "Explain machine learning in simple terms"}'
```

**Response:**
```json
{
  "question": "Explain machine learning...",
  "answer": "Machine learning is...",
  "promptTokens": 25,
  "completionTokens": 150,
  "totalTokens": 175,
  "cost": 0.0105,
  "durationMs": 1234
}
```

#### Get Cost Statistics
```bash
curl http://localhost:8080/api/cost/statistics
```

**Response:**
```json
{
  "totalRequests": 45,
  "totalPromptTokens": 1250,
  "totalCompletionTokens": 6780,
  "totalTokens": 8030,
  "totalCost": 0.4455,
  "avgTokensPerRequest": 178.4,
  "avgCostPerRequest": 0.0099
}
```

### Response Caching

**Save costs by caching responses!**

#### First Call (Cache Miss)
```bash
curl -X POST http://localhost:8080/api/cost/cached-query \
  -H "Content-Type: application/json" \
  -d '{"question": "What is AI?"}'
```

**Response:**
```json
{
  "question": "What is AI?",
  "answer": "Artificial Intelligence...",
  "fromCache": false,
  "apiCallDurationMs": 1250
}
```

**Cost:** ~$0.01

#### Second Call (Cache Hit)
```bash
curl -X POST http://localhost:8080/api/cost/cached-query \
  -H "Content-Type: application/json" \
  -d '{"question": "What is AI?"}'
```

**Response:**
```json
{
  "question": "What is AI?",
  "answer": "Artificial Intelligence...",
  "fromCache": true,
  "apiCallDurationMs": 0
}
```

**Cost:** $0.00 (from cache!)

#### Cache Statistics
```bash
curl http://localhost:8080/api/cost/cache-stats
```

**Response:**
```json
{
  "totalRequests": 100,
  "hits": 65,
  "misses": 35,
  "hitRate": 65.0,
  "cachedEntries": 35
}
```

**Savings:** 65% reduction in API calls!

#### Compare Caching Benefits
```bash
curl -X POST http://localhost:8080/api/cost/compare-caching \
  -H "Content-Type: application/json" \
  -d '{"question": "What is machine learning?"}'
```

Shows side-by-side comparison of cached vs non-cached performance.

### Cost Optimization Tips

1. **Use Caching**
   - Cache frequently asked questions
   - Save 50-80% on API costs

2. **Set Token Limits**
   - Limit max_tokens to control costs
   - Shorter responses = lower costs

3. **Choose Right Model**
   - GPT-3.5-turbo: $0.002 per 1K tokens (cheaper)
   - GPT-4: $0.06 per 1K tokens (better quality)

4. **Optimize Prompts**
   - Concise prompts save tokens
   - Remove unnecessary context

---

## 📊 Feature 4: Observability

### Metrics

**Tracked Metrics:**
- Total requests
- Success/failure rates
- Response times (avg, max)
- Active requests
- Token usage

#### Query with Full Observability
```bash
curl -X POST http://localhost:8080/api/observability/query \
  -H "Content-Type: application/json" \
  -d '{"question": "What is Spring AI?"}'
```

**Logs:**
```
2025-01-15 10:23:45 [http-nio-8080-exec-1] INFO  c.e.s.service.ObservableAiService - AI Request [abc-123] - Question: What is Spring AI?
2025-01-15 10:23:47 [http-nio-8080-exec-1] INFO  c.e.s.service.ObservableAiService - AI Response [abc-123] - Length: 245 chars
```

#### Get Metrics Snapshot
```bash
curl http://localhost:8080/api/observability/metrics
```

**Response:**
```json
{
  "totalRequests": 156,
  "successfulRequests": 152,
  "failedRequests": 4,
  "activeRequests": 2,
  "timedRequests": 156,
  "avgResponseTimeMs": 1234.5,
  "maxResponseTimeMs": 3456.7,
  "successRate": 97.44
}
```

#### Health Check
```bash
curl http://localhost:8080/api/observability/health
```

**Response:**
```json
{
  "status": "healthy",
  "successRate": "97.44%",
  "activeRequests": 2,
  "avgResponseTime": "1234.50ms"
}
```

### Prometheus Metrics

Access Prometheus metrics:
```bash
curl http://localhost:8080/actuator/prometheus
```

**Available Metrics:**
- `ai_requests_total` - Total requests
- `ai_requests_success` - Successful requests
- `ai_requests_error` - Failed requests
- `ai_response_time` - Response time histogram
- `ai_active_requests` - Current active requests

### Spring Boot Actuator

#### Health Endpoint
```bash
curl http://localhost:8080/actuator/health
```

#### Info Endpoint
```bash
curl http://localhost:8080/actuator/info
```

#### All Metrics
```bash
curl http://localhost:8080/actuator/metrics
```

### Distributed Tracing

**Zipkin Integration** (if Zipkin is running)

1. Start Zipkin:
```bash
docker run -d -p 9411:9411 openzipkin/zipkin
```

2. Make requests
3. View traces: http://localhost:9411

---

## 🚀 Feature 5: Deployment

### Docker Deployment

#### Build Docker Image
```bash
docker build -t spring-ai-prod:latest .
```

#### Run Container
```bash
docker run -p 8080:8080 \
  -e OPENAI_API_KEY=sk-your-key \
  spring-ai-prod:latest
```

### Docker Compose

#### Start All Services
```bash
docker-compose up -d
```

**Includes:**
- Spring AI application
- Redis (for caching)
- Prometheus (metrics)
- Grafana (dashboards)

#### Stop Services
```bash
docker-compose down
```

### Kubernetes Deployment

#### Deploy to Kubernetes
```bash
# Create secret for API key
kubectl create secret generic ai-secrets \
  --from-literal=openai-api-key=sk-your-key

# Deploy application
kubectl apply -f k8s/deployment.yaml
kubectl apply -f k8s/service.yaml

# Check status
kubectl get pods
kubectl get services
```

#### Scale Application
```bash
# Scale to 3 replicas
kubectl scale deployment spring-ai-app --replicas=3
```

---

## API Endpoints Summary

### Function Calling
```
POST   /api/functions/ask          # AI calls functions automatically
GET    /api/functions/examples     # Get function examples
```

### Security
```
POST   /api/security/secure-query      # Validated & sanitized query
POST   /api/security/rate-limited      # Rate-limited query
GET    /api/security/rate-limit-status # Check rate limit
POST   /api/security/test-validation   # Test security validation
```

### Cost Management
```
POST   /api/cost/tracked-query     # Query with cost tracking
GET    /api/cost/statistics        # Get cost statistics
POST   /api/cost/cached-query      # Cached query (cost saving)
GET    /api/cost/cache-stats       # Cache statistics
POST   /api/cost/compare-caching   # Compare caching benefits
POST   /api/cost/clear-cache       # Clear cache
POST   /api/cost/reset             # Reset statistics
```

### Observability
```
POST   /api/observability/query    # Observable query
GET    /api/observability/metrics  # Get metrics
GET    /api/observability/health   # Health check
```

### Actuator (Management)
```
GET    /actuator/health            # Application health
GET    /actuator/info              # Application info
GET    /actuator/metrics           # All metrics
GET    /actuator/prometheus        # Prometheus metrics
```

---

## Project Structure

```
spring-ai-section4/
├── src/main/java/com/example/springai/
│   ├── SpringAiSection4Application.java
│   ├── config/
│   │   └── ProductionConfig.java           # ChatClient + Cache config
│   ├── controller/
│   │   ├── FunctionCallingController.java  # Function calling API
│   │   ├── SecurityController.java         # Security patterns
│   │   ├── CostManagementController.java   # Cost tracking & caching
│   │   └── ObservabilityController.java    # Metrics & monitoring
│   ├── service/
│   │   ├── SecureAiService.java           # Input validation
│   │   ├── RateLimitedAiService.java      # Rate limiting
│   │   ├── CostTrackingService.java       # Token/cost tracking
│   │   ├── CachedAiService.java           # Response caching
│   │   └── ObservableAiService.java       # Metrics collection
│   ├── function/
│   │   ├── WeatherFunction.java           # Weather API
│   │   ├── StockPriceFunction.java        # Stock prices
│   │   ├── SendEmailFunction.java         # Email sending
│   │   └── CalculatorFunction.java        # Math operations
│   ├── exception/
│   │   ├── SecurityException.java
│   │   └── RateLimitException.java
│   └── model/
│       └── (response models)
├── Dockerfile                              # Docker build
├── docker-compose.yml                      # Full stack
├── k8s/                                    # Kubernetes manifests
│   ├── deployment.yaml
│   └── service.yaml
├── README.md                               # This file
└── TESTING.md                              # Test guide
```

---

## Production Checklist

### Security ✓
- [x] API keys in environment variables
- [x] Input validation
- [x] Rate limiting (10/min per user)
- [x] Prompt injection defense
- [x] Sanitization

### Cost Management ✓
- [x] Token usage tracking
- [x] Cost monitoring
- [x] Response caching
- [x] Statistics dashboard

### Observability ✓
- [x] Comprehensive logging
- [x] Metrics (Micrometer)
- [x] Health checks
- [x] Prometheus integration
- [x] Distributed tracing (Zipkin)

### Deployment ✓
- [x] Dockerized
- [x] Docker Compose
- [x] Kubernetes manifests
- [x] Health probes
- [x] Horizontal scaling

---

## Performance & Costs

### Typical Costs (GPT-4)
```
Single Query:
- Prompt: 30 tokens × $0.03/1K = $0.0009
- Response: 200 tokens × $0.06/1K = $0.012
- Total: ~$0.013

1,000 Queries/day:
- Without caching: $13/day ($390/month)
- With 60% cache hit: $5.20/day ($156/month)
- Savings: $234/month (60%)
```

### Response Times
```
Without Caching: ~1200ms avg
With Caching: ~50ms avg (cache hit)
Improvement: 24x faster
```

---

## Monitoring & Alerts

### Key Metrics to Monitor

1. **Success Rate** - Should be > 95%
2. **Average Response Time** - Should be < 2000ms
3. **Cost per Day** - Set budget alerts
4. **Cache Hit Rate** - Target > 50%
5. **Rate Limit Hits** - Monitor for abuse

### Setting Up Alerts

```yaml
# Example Prometheus alert
- alert: HighAIErrorRate
  expr: ai_requests_error / ai_requests_total > 0.05
  for: 5m
  annotations:
    summary: "High AI error rate detected"
```

---

## Troubleshooting

### Issue: Rate limit exceeded
**Solution:** Wait 1 minute or increase rate limit in config

### Issue: High costs
**Solution:** 
- Enable caching
- Reduce max_tokens
- Use GPT-3.5-turbo for simpler queries

### Issue: Slow responses
**Solution:**
- Check network latency
- Enable caching
- Monitor active requests

### Issue: Security validation blocking valid input
**Solution:**
- Review blocked patterns in `SecureAiService`
- Adjust validation rules
- Check input length

---

## Best Practices

### 1. Security
- Always validate user input
- Use rate limiting
- Never hardcode API keys
- Monitor for suspicious patterns

### 2. Cost Optimization
- Cache frequently asked questions
- Set appropriate token limits
- Use cheaper models when possible
- Monitor daily costs

### 3. Observability
- Log all requests with IDs
- Track success/failure rates
- Monitor response times
- Set up alerts

### 4. Scalability
- Use horizontal scaling (Kubernetes)
- Implement connection pooling
- Cache aggressively
- Load balance requests

---

## Next Steps

1. **Explore All Features** - Try each endpoint
2. **Monitor Costs** - Track token usage
3. **Test Security** - Try blocked inputs
4. **Deploy** - Use Docker/Kubernetes
5. **Customize** - Add your own functions

---

## Resources

- Spring AI Docs: https://docs.spring.io/spring-ai/reference/
- OpenAI API: https://platform.openai.com/docs
- Prometheus: https://prometheus.io/
- Micrometer: https://micrometer.io/

## License
MIT License - Free for learning and development
