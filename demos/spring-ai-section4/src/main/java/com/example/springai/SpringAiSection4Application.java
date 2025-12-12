package com.example.springai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class SpringAiSection4Application {
    
    public static void main(String[] args) {
        SpringApplication.run(SpringAiSection4Application.class, args);
    }
}
