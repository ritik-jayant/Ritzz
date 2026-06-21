package com.ritik;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * RitzzApplication - Main entry point for the Ritzz AI Interview Preparation Platform.
 * This class bootstraps the entire Spring Boot application.
 */
@SpringBootApplication
public class RitzzApplication {

    public static void main(String[] args) {
        SpringApplication.run(RitzzApplication.class, args);
        System.out.println("Ritzz Application Started Successfully");
        System.out.println("http://localhost:8080");
    }
}