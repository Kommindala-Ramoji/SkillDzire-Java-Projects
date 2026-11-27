package com.skilldezire.ems;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Employee Management System Spring Boot application.
 */
@SpringBootApplication
public class EmsApplication {

    /**
     * Launches the Spring Boot application context.
     *
     * @param args command-line arguments passed at startup
     */
    public static void main(String[] args) {
        SpringApplication.run(EmsApplication.class, args);
    }
}
