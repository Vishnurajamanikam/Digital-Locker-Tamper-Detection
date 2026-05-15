package com.digitallocker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Digital Identity Locker Application
 * Main entry point for the Spring Boot application.
 *
 * Features:
 * - Secure document storage with SHA-256 hashing
 * - Tamper detection via hash comparison
 * - Session-based Lock File authentication
 * - Admin panel for user and document management
 */
@SpringBootApplication
public class DigitalLockerApplication {

    public static void main(String[] args) {
        SpringApplication.run(DigitalLockerApplication.class, args);
        System.out.println("========================================");
        System.out.println("  Digital Identity Locker is Running!");
        System.out.println("  URL: http://localhost:8080");
        System.out.println("========================================");
    }
}
