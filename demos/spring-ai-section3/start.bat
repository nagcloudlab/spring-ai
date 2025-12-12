@echo off
echo ======================================
echo Spring AI Section 3 - RAG and Vector Stores
echo ======================================
echo.

REM Check if OPENAI_API_KEY is set
if "%OPENAI_API_KEY%"=="" (
    echo ERROR: OPENAI_API_KEY environment variable is not set!
    echo.
    echo Please set it using:
    echo   set OPENAI_API_KEY=sk-your-api-key-here
    echo.
    pause
    exit /b 1
)

echo [OK] OPENAI_API_KEY is set
echo.

REM Check if Java is installed
java -version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java is not installed!
    echo Please install Java 17 or later
    pause
    exit /b 1
)

echo [OK] Java is installed
java -version
echo.

REM Check if Maven is installed
mvn -version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Maven is not installed!
    echo Please install Maven 3.6 or later
    pause
    exit /b 1
)

echo [OK] Maven is installed
mvn -version | findstr "Apache Maven"
echo.

echo Building project...
call mvn clean install -q

if errorlevel 1 (
    echo [ERROR] Build failed!
    pause
    exit /b 1
)

echo [OK] Build successful
echo.
echo Starting application...
echo Application will be available at: http://localhost:8080
echo.
echo Sample data will be automatically loaded on startup!
echo.
echo Try these endpoints:
echo   - http://localhost:8080/api/documents/health
echo   - POST http://localhost:8080/api/rag/ask
echo   - GET http://localhost:8080/api/rag/examples
echo.
echo See README.md and TESTING.md for full documentation
echo.
echo Press Ctrl+C to stop
echo.

call mvn spring-boot:run
