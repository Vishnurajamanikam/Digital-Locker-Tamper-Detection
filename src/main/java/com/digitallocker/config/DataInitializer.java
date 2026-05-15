package com.digitallocker.config;

import com.digitallocker.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Data Initializer - Runs on application startup.
 * Creates admin user and upload directory if they don't exist.
 */
@Configuration
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserService userService;

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Override
    public void run(String... args) throws Exception {
        // Create upload directory
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
            System.out.println("📁 Upload directory created: " + uploadPath.toAbsolutePath());
        }

        // Create default admin user
        userService.createAdminIfNotExists();
        System.out.println("👤 Admin user ready: admin@digitallocker.com / admin123");
    }
}
