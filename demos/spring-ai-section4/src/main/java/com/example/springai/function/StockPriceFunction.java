package com.example.springai.function;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Description;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Random;
import java.util.function.Function;

/**
 * Stock price function - simulates getting stock prices
 */
@Component
@Slf4j
@Description("Get current stock price for a given symbol")
public class StockPriceFunction implements Function<StockPriceFunction.Request, StockPriceFunction.Response> {
    
    private final Random random = new Random();
    
    @Override
    public Response apply(Request request) {
        log.info("Stock price function called for symbol: {}", request.symbol());
        
        // Simulate API call
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Simulate stock data
        double basePrice = switch (request.symbol().toUpperCase()) {
            case "AAPL" -> 175.0;
            case "GOOGL" -> 140.0;
            case "MSFT" -> 380.0;
            case "AMZN" -> 150.0;
            case "TSLA" -> 250.0;
            default -> 100.0;
        };
        
        // Add random variation
        double variation = (random.nextDouble() - 0.5) * 10;
        double currentPrice = basePrice + variation;
        
        // Calculate change
        double change = variation;
        double changePercent = (change / basePrice) * 100;
        
        return new Response(
            request.symbol().toUpperCase(),
            round(currentPrice, 2),
            round(change, 2),
            round(changePercent, 2),
            "USD"
        );
    }
    
    private double round(double value, int places) {
        BigDecimal bd = BigDecimal.valueOf(value);
        bd = bd.setScale(places, RoundingMode.HALF_UP);
        return bd.doubleValue();
    }
    
    public record Request(
        @JsonProperty(required = true, value = "symbol")
        @JsonPropertyDescription("Stock symbol, e.g., 'AAPL', 'GOOGL', 'MSFT'")
        String symbol
    ) {}
    
    public record Response(
        String symbol,
        double currentPrice,
        double change,
        double changePercent,
        String currency
    ) {}
}
