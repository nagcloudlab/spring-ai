package com.example.springai.function;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Description;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.function.Function;

/**
 * Calculator function for mathematical operations
 */
@Component
@Slf4j
@Description("Perform mathematical calculations")
public class CalculatorFunction implements Function<CalculatorFunction.Request, CalculatorFunction.Response> {
    
    @Override
    public Response apply(Request request) {
        log.info("Calculator function called - Operation: {}, Numbers: {}, {}", 
            request.operation(), request.num1(), request.num2());
        
        try {
            BigDecimal result = switch (request.operation().toLowerCase()) {
                case "add" -> BigDecimal.valueOf(request.num1())
                    .add(BigDecimal.valueOf(request.num2()));
                case "subtract" -> BigDecimal.valueOf(request.num1())
                    .subtract(BigDecimal.valueOf(request.num2()));
                case "multiply" -> BigDecimal.valueOf(request.num1())
                    .multiply(BigDecimal.valueOf(request.num2()));
                case "divide" -> {
                    if (request.num2() == 0) {
                        throw new ArithmeticException("Division by zero");
                    }
                    yield BigDecimal.valueOf(request.num1())
                        .divide(BigDecimal.valueOf(request.num2()), 10, RoundingMode.HALF_UP);
                }
                default -> throw new IllegalArgumentException(
                    "Unknown operation: " + request.operation());
            };
            
            return new Response(
                true,
                result.doubleValue(),
                null
            );
            
        } catch (Exception e) {
            log.error("Calculator error", e);
            return new Response(
                false,
                0.0,
                e.getMessage()
            );
        }
    }
    
    public record Request(
        @JsonProperty(required = true, value = "operation")
        @JsonPropertyDescription("Mathematical operation: 'add', 'subtract', 'multiply', or 'divide'")
        String operation,
        
        @JsonProperty(required = true, value = "num1")
        @JsonPropertyDescription("First number")
        double num1,
        
        @JsonProperty(required = true, value = "num2")
        @JsonPropertyDescription("Second number")
        double num2
    ) {}
    
    public record Response(
        boolean success,
        double result,
        String error
    ) {}
}
