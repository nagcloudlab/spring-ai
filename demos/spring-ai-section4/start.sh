#!/bin/bash

echo "============================================"
echo "Spring AI Section 4 - Production Patterns"
echo "============================================"
echo ""

# Check if OPENAI_API_KEY is set
if [ -z "$OPENAI_API_KEY" ]; then
    echo "ERROR: OPENAI_API_KEY environment variable is not set!"
    echo ""
    echo "Please set it using:"
    echo "  export OPENAI_API_KEY=sk-your-api-key-here"
    echo ""
    exit 1
fi

echo "✓ OPENAI_API_KEY is set"
echo ""

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "ERROR: Java is not installed!"
    echo "Please install Java 17 or later"
    exit 1
fi

echo "✓ Java is installed: $(java -version 2>&1 | head -n 1)"
echo ""

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "ERROR: Maven is not installed!"
    echo "Please install Maven 3.6 or later"
    exit 1
fi

echo "✓ Maven is installed: $(mvn -version | head -n 1)"
echo ""

echo "Building project..."
mvn clean install -q

if [ $? -eq 0 ]; then
    echo "✓ Build successful"
    echo ""
    echo "Starting application..."
    echo "Application will be available at: http://localhost:8080"
    echo ""
    echo "Key Features:"
    echo "  - Function Calling: http://localhost:8080/api/functions/ask"
    echo "  - Security: http://localhost:8080/api/security/*"
    echo "  - Cost Management: http://localhost:8080/api/cost/*"
    echo "  - Observability: http://localhost:8080/api/observability/*"
    echo "  - Actuator: http://localhost:8080/actuator/*"
    echo ""
    echo "See README.md and TESTING.md for full documentation"
    echo ""
    echo "Press Ctrl+C to stop"
    echo ""
    mvn spring-boot:run
else
    echo "✗ Build failed!"
    exit 1
fi
