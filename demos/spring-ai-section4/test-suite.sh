#!/bin/bash

echo "============================================"
echo "Quick Test Suite - Spring AI Section 4"
echo "============================================"
echo ""

BASE_URL="http://localhost:8080"

echo "Test 1: Health Check"
echo "--------------------"
curl -s $BASE_URL/actuator/health | jq
echo ""

echo "Test 2: Function Calling - Weather"
echo "----------------------------------"
curl -s -X POST $BASE_URL/api/functions/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "What is the weather in New York?"}' | jq '.answer'
echo ""

echo "Test 3: Security - Valid Query"
echo "------------------------------"
curl -s -X POST $BASE_URL/api/security/secure-query \
  -H "Content-Type: application/json" \
  -d '{"question": "What is AI?"}' | jq '.answer'
echo ""

echo "Test 4: Cost Tracking"
echo "--------------------"
curl -s -X POST $BASE_URL/api/cost/tracked-query \
  -H "Content-Type: application/json" \
  -d '{"question": "Explain quantum computing"}' | jq '{cost, totalTokens}'
echo ""

echo "Test 5: Cached Query (First Call)"
echo "---------------------------------"
curl -s -X POST $BASE_URL/api/cost/cached-query \
  -H "Content-Type: application/json" \
  -d '{"question": "What is machine learning?"}' | jq '{fromCache, apiCallDurationMs}'
echo ""

echo "Test 6: Cached Query (Second Call - Should be cached)"
echo "----------------------------------------------------"
curl -s -X POST $BASE_URL/api/cost/cached-query \
  -H "Content-Type: application/json" \
  -d '{"question": "What is machine learning?"}' | jq '{fromCache, apiCallDurationMs}'
echo ""

echo "Test 7: Observability Metrics"
echo "----------------------------"
curl -s $BASE_URL/api/observability/metrics | jq '{totalRequests, successRate, avgResponseTimeMs}'
echo ""

echo "Test 8: Cost Statistics"
echo "----------------------"
curl -s $BASE_URL/api/cost/statistics | jq '{totalRequests, totalCost, avgCostPerRequest}'
echo ""

echo "Test 9: Cache Statistics"
echo "-----------------------"
curl -s $BASE_URL/api/cost/cache-stats | jq '{hitRate, cachedEntries}'
echo ""

echo "Test 10: Prometheus Metrics"
echo "--------------------------"
curl -s $BASE_URL/actuator/prometheus | grep -E "ai_requests_total|ai_requests_success"
echo ""

echo "============================================"
echo "All tests complete!"
echo "============================================"
