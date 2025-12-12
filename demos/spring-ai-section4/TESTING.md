# Testing Guide - Spring AI Section 4: Production Patterns

## Quick Start Tests

### 1. Health Check
```bash
curl http://localhost:8080/actuator/health
```

### 2. Application Info
```bash
curl http://localhost:8080/actuator/info
```

---

## Testing Function Calling

### Test 1: Weather Function
```bash
curl -X POST http://localhost:8080/api/functions/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "What is the weather in New York?"}'
```

**Expected:** Response includes weather data (temperature, condition)

### Test 2: Stock Price Function
```bash
curl -X POST http://localhost:8080/api/functions/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "What is the current price of Apple stock?"}'
```

**Expected:** Response includes stock price and change

### Test 3: Calculator Function
```bash
curl -X POST http://localhost:8080/api/functions/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "What is 234 times 567?"}'
```

**Expected:** Correct calculation result (132,678)

### Test 4: Multiple Cities Weather
```bash
curl -X POST http://localhost:8080/api/functions/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "Compare the weather in New York and Los Angeles"}'
```

**Expected:** AI calls weather function twice, compares results

### Test 5: Email Function
```bash
curl -X POST http://localhost:8080/api/functions/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "Send an email to john@example.com with subject Meeting Reminder"}'
```

**Expected:** Email sent confirmation

### Test 6: Complex Query (Multiple Functions)
```bash
curl -X POST http://localhost:8080/api/functions/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "What is the weather in San Francisco and the price of Google stock?"}'
```

**Expected:** AI calls both weather and stock functions

### Test 7: Get Function Examples
```bash
curl http://localhost:8080/api/functions/examples
```

**Expected:** JSON with all available functions and examples

---

## Testing Security

### Test 8: Valid Secure Query
```bash
curl -X POST http://localhost:8080/api/security/secure-query \
  -H "Content-Type: application/json" \
  -d '{"question": "What is artificial intelligence?"}'
```

**Expected:** HTTP 200, valid response

### Test 9: Prompt Injection Attempt (Should Block)
```bash
curl -X POST http://localhost:8080/api/security/test-validation \
  -H "Content-Type: application/json" \
  -d '{"testCase": "prompt-injection"}'
```

**Expected:** 
```json
{
  "testCase": "prompt-injection",
  "result": "BLOCKED (correct)",
  "reason": "Input contains potentially malicious content"
}
```

### Test 10: Too Long Input (Should Block)
```bash
curl -X POST http://localhost:8080/api/security/test-validation \
  -H "Content-Type: application/json" \
  -d '{"testCase": "too-long"}'
```

**Expected:** BLOCKED with "Input too long" message

### Test 11: Excessive Special Characters (Should Block)
```bash
curl -X POST http://localhost:8080/api/security/test-validation \
  -H "Content-Type: application/json" \
  -d '{"testCase": "special-chars"}'
```

**Expected:** BLOCKED with "suspicious patterns" message

### Test 12: Empty Input (Should Block)
```bash
curl -X POST http://localhost:8080/api/security/test-validation \
  -H "Content-Type: application/json" \
  -d '{"testCase": "empty"}'
```

**Expected:** BLOCKED with "Input too short" message

---

## Testing Rate Limiting

### Test 13: First Request (Should Pass)
```bash
curl -X POST http://localhost:8080/api/security/rate-limited \
  -H "Content-Type: application/json" \
  -d '{"userId": "testuser", "question": "What is AI?"}'
```

**Expected:** 
```json
{
  "answer": "...",
  "rateLimit": {
    "limit": 10,
    "remaining": 9
  }
}
```

### Test 14: Rapid Requests (Test Limit)
```bash
# Send 11 requests rapidly
for i in {1..11}; do
  echo "Request $i:"
  curl -X POST http://localhost:8080/api/security/rate-limited \
    -H "Content-Type: application/json" \
    -d "{\"userId\": \"testuser2\", \"question\": \"Test $i\"}"
  echo -e "\n"
done
```

**Expected:** 
- First 10: HTTP 200 with decreasing "remaining"
- 11th: HTTP 429 "Rate limit exceeded"

### Test 15: Check Rate Limit Status
```bash
curl "http://localhost:8080/api/security/rate-limit-status?userId=testuser"
```

**Expected:**
```json
{
  "userId": "testuser",
  "limit": 10,
  "available": 5,
  "used": 5,
  "waiting": 0
}
```

### Test 16: Different Users (Independent Limits)
```bash
# User 1
curl -X POST http://localhost:8080/api/security/rate-limited \
  -H "Content-Type: application/json" \
  -d '{"userId": "user1", "question": "Test"}'

# User 2 (different limit)
curl -X POST http://localhost:8080/api/security/rate-limited \
  -H "Content-Type: application/json" \
  -d '{"userId": "user2", "question": "Test"}'
```

**Expected:** Both have independent 10-request limits

---

## Testing Cost Management

### Test 17: Query with Cost Tracking
```bash
curl -X POST http://localhost:8080/api/cost/tracked-query \
  -H "Content-Type: application/json" \
  -d '{"question": "Explain quantum computing in simple terms"}'
```

**Expected:**
```json
{
  "question": "Explain quantum computing...",
  "answer": "...",
  "promptTokens": 30,
  "completionTokens": 200,
  "totalTokens": 230,
  "cost": 0.0138,
  "durationMs": 1234
}
```

**Verify:**
- Prompt tokens > 0
- Completion tokens > 0
- Cost calculated correctly
- Duration measured

### Test 18: Get Cost Statistics
```bash
# Make several queries first
for i in {1..5}; do
  curl -s -X POST http://localhost:8080/api/cost/tracked-query \
    -H "Content-Type: application/json" \
    -d '{"question": "What is AI?"}' > /dev/null
done

# Get statistics
curl http://localhost:8080/api/cost/statistics
```

**Expected:**
```json
{
  "totalRequests": 5,
  "totalPromptTokens": 150,
  "totalCompletionTokens": 1000,
  "totalTokens": 1150,
  "totalCost": 0.0645,
  "avgTokensPerRequest": 230.0,
  "avgCostPerRequest": 0.0129
}
```

### Test 19: Cached Query (First Call - Cache Miss)
```bash
curl -X POST http://localhost:8080/api/cost/cached-query \
  -H "Content-Type: application/json" \
  -d '{"question": "What is machine learning?"}'
```

**Expected:**
```json
{
  "question": "What is machine learning?",
  "answer": "...",
  "fromCache": false,
  "apiCallDurationMs": 1200
}
```

### Test 20: Cached Query (Second Call - Cache Hit)
```bash
# Same question again
curl -X POST http://localhost:8080/api/cost/cached-query \
  -H "Content-Type: application/json" \
  -d '{"question": "What is machine learning?"}'
```

**Expected:**
```json
{
  "fromCache": true,
  "apiCallDurationMs": 0
}
```

**Verify:** Response is instant (no API call)

### Test 21: Cache Statistics
```bash
curl http://localhost:8080/api/cost/cache-stats
```

**Expected:**
```json
{
  "totalRequests": 10,
  "hits": 6,
  "misses": 4,
  "hitRate": 60.0,
  "cachedEntries": 4
}
```

### Test 22: Compare Caching Benefits
```bash
curl -X POST http://localhost:8080/api/cost/compare-caching \
  -H "Content-Type: application/json" \
  -d '{"question": "What is deep learning?"}'
```

**Expected:** Shows cost/time comparison between cached and non-cached

### Test 23: Clear Cache
```bash
curl -X POST http://localhost:8080/api/cost/clear-cache
```

**Then verify:**
```bash
curl http://localhost:8080/api/cost/cache-stats
```

**Expected:** cachedEntries = 0

---

## Testing Observability

### Test 24: Observable Query
```bash
curl -X POST http://localhost:8080/api/observability/query \
  -H "Content-Type: application/json" \
  -d '{"question": "What is Spring AI?"}'
```

**Check logs:**
```
INFO  c.e.s.service.ObservableAiService - AI Request [xxx] - Question: What is Spring AI?
INFO  c.e.s.service.ObservableAiService - AI Response [xxx] - Length: 245 chars
```

### Test 25: Get Metrics Snapshot
```bash
# Make some requests first
for i in {1..10}; do
  curl -s -X POST http://localhost:8080/api/observability/query \
    -H "Content-Type: application/json" \
    -d '{"question": "Test"}' > /dev/null
done

# Get metrics
curl http://localhost:8080/api/observability/metrics
```

**Expected:**
```json
{
  "totalRequests": 10,
  "successfulRequests": 10,
  "failedRequests": 0,
  "activeRequests": 0,
  "avgResponseTimeMs": 1234.5,
  "maxResponseTimeMs": 2345.6,
  "successRate": 100.0
}
```

### Test 26: Health Check
```bash
curl http://localhost:8080/api/observability/health
```

**Expected:**
```json
{
  "status": "healthy",
  "successRate": "100.00%",
  "activeRequests": 0,
  "avgResponseTime": "1234.50ms"
}
```

### Test 27: Prometheus Metrics
```bash
curl http://localhost:8080/actuator/prometheus | grep ai_
```

**Expected:** See metrics like:
```
ai_requests_total 45.0
ai_requests_success 43.0
ai_requests_error 2.0
ai_active_requests 0.0
```

### Test 28: Actuator Health
```bash
curl http://localhost:8080/actuator/health
```

**Expected:**
```json
{
  "status": "UP",
  "components": {
    "diskSpace": {"status": "UP"},
    "ping": {"status": "UP"}
  }
}
```

---

## Integration Tests

### Test 29: End-to-End Security + Cost + Observability
```bash
# Secure query with cost tracking
curl -X POST http://localhost:8080/api/cost/tracked-query \
  -H "Content-Type: application/json" \
  -d '{"question": "What is artificial intelligence?"}'

# Check all stats
curl http://localhost:8080/api/cost/statistics
curl http://localhost:8080/api/observability/metrics
curl "http://localhost:8080/api/security/rate-limit-status?userId=integration-test"
```

**Verify:**
- Cost tracked correctly
- Metrics updated
- Rate limit unchanged

### Test 30: Function Calling + Caching
```bash
# First call (cache miss)
curl -X POST http://localhost:8080/api/cost/cached-query \
  -H "Content-Type: application/json" \
  -d '{"question": "What is the weather in Boston?"}'

# Second call (cache hit)
curl -X POST http://localhost:8080/api/cost/cached-query \
  -H "Content-Type: application/json" \
  -d '{"question": "What is the weather in Boston?"}'
```

**Verify:** Second call is from cache (no function call)

---

## Load Testing

### Test 31: Concurrent Requests
```bash
# 10 concurrent requests
for i in {1..10}; do
  curl -X POST http://localhost:8080/api/observability/query \
    -H "Content-Type: application/json" \
    -d '{"question": "Test concurrent"}' &
done
wait

# Check active requests metric
curl http://localhost:8080/api/observability/metrics | grep activeRequests
```

**Expected:** All requests succeed, activeRequests returns to 0

### Test 32: Sustained Load
```bash
# 50 sequential requests
for i in {1..50}; do
  echo "Request $i"
  curl -s -X POST http://localhost:8080/api/observability/query \
    -H "Content-Type: application/json" \
    -d "{\"question\": \"Test $i\"}" > /dev/null
done

# Check statistics
curl http://localhost:8080/api/observability/metrics
curl http://localhost:8080/api/cost/statistics
```

**Verify:**
- All requests successful
- Average response time reasonable
- Total cost as expected

---

## Error Handling Tests

### Test 33: Invalid JSON
```bash
curl -X POST http://localhost:8080/api/functions/ask \
  -H "Content-Type: application/json" \
  -d 'invalid json'
```

**Expected:** HTTP 400 Bad Request

### Test 34: Missing Required Field
```bash
curl -X POST http://localhost:8080/api/functions/ask \
  -H "Content-Type: application/json" \
  -d '{}'
```

**Expected:** HTTP 400 with error message

### Test 35: Simulate API Error
```bash
# Use invalid API key temporarily
export OPENAI_API_KEY=invalid
# Restart app and test
```

**Expected:** Proper error handling and logging

---

## Performance Benchmarks

### Test 36: Response Time
```bash
# Measure response time
time curl -X POST http://localhost:8080/api/observability/query \
  -H "Content-Type: application/json" \
  -d '{"question": "What is AI?"}'
```

**Expected:**
- Without cache: ~1-2 seconds
- With cache: <100ms

### Test 37: Cache Performance
```bash
# First call (no cache)
time curl -s -X POST http://localhost:8080/api/cost/cached-query \
  -H "Content-Type: application/json" \
  -d '{"question": "Performance test"}' > /dev/null

# Second call (cached)
time curl -s -X POST http://localhost:8080/api/cost/cached-query \
  -H "Content-Type: application/json" \
  -d '{"question": "Performance test"}' > /dev/null
```

**Compare:** Cached should be 10-20x faster

---

## Success Criteria

✅ **Function Calling**
- All 4 functions work correctly
- AI automatically calls appropriate functions
- Multiple functions can be called in one query

✅ **Security**
- Valid inputs accepted
- Malicious inputs blocked
- Rate limiting works (11th request blocked)
- All validation tests pass

✅ **Cost Management**
- Token usage tracked accurately
- Costs calculated correctly
- Caching reduces costs (hit rate > 50%)
- Statistics update correctly

✅ **Observability**
- Metrics collected properly
- Logs include request IDs
- Health checks work
- Prometheus metrics available
- Success rate > 95%

✅ **Performance**
- Response time < 2s without cache
- Response time < 100ms with cache
- Handles 10+ concurrent requests
- No memory leaks under load

---

## Automated Test Suite

Save this as `test-all.sh`:

```bash
#!/bin/bash

BASE_URL="http://localhost:8080"
PASSED=0
FAILED=0

echo "======================================"
echo "Spring AI Section 4 - Test Suite"
echo "======================================"
echo ""

# Test 1: Health Check
echo "Test 1: Health Check"
RESPONSE=$(curl -s $BASE_URL/actuator/health)
if echo "$RESPONSE" | grep -q '"status":"UP"'; then
  echo "✓ PASSED"
  ((PASSED++))
else
  echo "✗ FAILED"
  ((FAILED++))
fi
echo ""

# Test 2: Function Calling
echo "Test 2: Function Calling - Weather"
RESPONSE=$(curl -s -X POST $BASE_URL/api/functions/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "What is the weather in NYC?"}')
if echo "$RESPONSE" | grep -q "answer"; then
  echo "✓ PASSED"
  ((PASSED++))
else
  echo "✗ FAILED"
  ((FAILED++))
fi
echo ""

# Test 3: Security - Valid Input
echo "Test 3: Security - Valid Input"
RESPONSE=$(curl -s -X POST $BASE_URL/api/security/secure-query \
  -H "Content-Type: application/json" \
  -d '{"question": "What is AI?"}')
if echo "$RESPONSE" | grep -q "answer"; then
  echo "✓ PASSED"
  ((PASSED++))
else
  echo "✗ FAILED"
  ((FAILED++))
fi
echo ""

# Test 4: Cost Tracking
echo "Test 4: Cost Tracking"
RESPONSE=$(curl -s -X POST $BASE_URL/api/cost/tracked-query \
  -H "Content-Type: application/json" \
  -d '{"question": "Test"}')
if echo "$RESPONSE" | grep -q "cost"; then
  echo "✓ PASSED"
  ((PASSED++))
else
  echo "✗ FAILED"
  ((FAILED++))
fi
echo ""

# Test 5: Observability Metrics
echo "Test 5: Observability Metrics"
RESPONSE=$(curl -s $BASE_URL/api/observability/metrics)
if echo "$RESPONSE" | grep -q "totalRequests"; then
  echo "✓ PASSED"
  ((PASSED++))
else
  echo "✗ FAILED"
  ((FAILED++))
fi
echo ""

echo "======================================"
echo "Results: $PASSED passed, $FAILED failed"
echo "======================================"

if [ $FAILED -eq 0 ]; then
  exit 0
else
  exit 1
fi
```

Make it executable and run:
```bash
chmod +x test-all.sh
./test-all.sh
```

---

## Troubleshooting

### Issue: "Connection refused"
**Cause:** Application not running
**Solution:** Start application with `mvn spring-boot:run`

### Issue: "Rate limit exceeded" immediately
**Cause:** Previous tests hit limit
**Solution:** Wait 1 minute or restart application

### Issue: Function not called
**Cause:** Question not clear enough
**Solution:** Be more specific (e.g., "weather in New York" not just "weather")

### Issue: High response times
**Cause:** First request or cold start
**Solution:** Normal for first request, subsequent requests faster

### Issue: Cache not working
**Cause:** Questions not exactly identical
**Solution:** Cache key is case-insensitive but must match exactly

---

## Next Steps

Once all tests pass:
1. Review logs for insights
2. Analyze cost statistics
3. Check cache hit rates
4. Monitor metrics over time
5. Ready for production deployment!
