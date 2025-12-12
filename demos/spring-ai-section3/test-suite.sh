#!/bin/bash

echo "======================================"
echo "Quick Test Suite - Spring AI RAG"
echo "======================================"
echo ""

BASE_URL="http://localhost:8080"

echo "Test 1: Health Check"
echo "--------------------"
curl -s $BASE_URL/api/documents/health | jq
echo ""

echo "Test 2: Get All Documents"
echo "-------------------------"
curl -s $BASE_URL/api/documents | jq '.totalDocuments, .documents[].filename'
echo ""

echo "Test 3: Vacation Policy Question"
echo "--------------------------------"
curl -s -X POST $BASE_URL/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "What is the vacation policy?"}' | jq '.answer'
echo ""

echo "Test 4: Remote Work Question"
echo "----------------------------"
curl -s -X POST $BASE_URL/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "Can I work remotely?"}' | jq '.answer'
echo ""

echo "Test 5: Password Reset Question"
echo "-------------------------------"
curl -s -X POST $BASE_URL/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "How do I reset my password?"}' | jq '.answer'
echo ""

echo "Test 6: Pricing Question"
echo "-----------------------"
curl -s -X POST $BASE_URL/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "What are the pricing plans?"}' | jq '.answer'
echo ""

echo "Test 7: Semantic Search - Synonym Test"
echo "--------------------------------------"
curl -s -X POST $BASE_URL/api/rag/ask \
  -H "Content-Type: application/json" \
  -d '{"question": "annual leave days"}' | jq '.answer'
echo ""

echo "Test 8: Ask with Sources"
echo "-----------------------"
curl -s -X POST $BASE_URL/api/rag/ask-with-sources \
  -H "Content-Type: application/json" \
  -d '{"question": "What health insurance is provided?", "topK": 2, "similarityThreshold": 0.7}' | jq '{answer: .answer, sourceCount: (.sources | length)}'
echo ""

echo "======================================"
echo "All tests complete!"
echo "======================================"
