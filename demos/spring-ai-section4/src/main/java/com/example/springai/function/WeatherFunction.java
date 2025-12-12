package com.example.springai.function;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Description;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Random;
import java.util.function.Function;

/**
 * Weather function that AI can call to get current weather
 * Simulates weather API for demonstration
 */
@Component
@Slf4j
@Description("Get current weather information for a city")
public class WeatherFunction implements Function<WeatherFunction.Request, WeatherFunction.Response> {
    
    private final Random random = new Random();
    
    @Override
    public Response apply(Request request) {
        log.info("Weather function called for city: {}", request.city());
        
        // Simulate API call
        try {
            Thread.sleep(100); // Simulate network delay
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Simulate weather data
        int temperature = 50 + random.nextInt(40); // 50-90°F
        String[] conditions = {"Sunny", "Cloudy", "Rainy", "Partly Cloudy", "Clear"};
        String condition = conditions[random.nextInt(conditions.length)];
        int humidity = 30 + random.nextInt(50); // 30-80%
        int windSpeed = 5 + random.nextInt(20); // 5-25 mph
        
        return new Response(
            request.city(),
            temperature,
            condition,
            humidity,
            windSpeed,
            "°F"
        );
    }
    
    public record Request(
        @JsonProperty(required = true, value = "city")
        @JsonPropertyDescription("The city name, e.g., 'New York', 'San Francisco'")
        String city
    ) {}
    
    public record Response(
        String city,
        int temperature,
        String condition,
        int humidity,
        int windSpeed,
        String unit
    ) {}
}
