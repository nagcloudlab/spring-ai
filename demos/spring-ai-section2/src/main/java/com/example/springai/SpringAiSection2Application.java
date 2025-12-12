package com.example.springai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableRetry
public class SpringAiSection2Application {
    
    public static void main(String[] args) {
        SpringApplication.run(SpringAiSection2Application.class, args);
    }
}
