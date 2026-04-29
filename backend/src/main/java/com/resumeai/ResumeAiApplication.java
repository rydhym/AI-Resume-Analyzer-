package com.resumeai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ResumeAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ResumeAiApplication.class, args);
        System.out.println("\n══════════════════════════════════════════");
        System.out.println("  Resume AI Analyzer is running!");
        System.out.println("  Backend:    http://localhost:8080");
        System.out.println("  H2 Console: http://localhost:8080/h2-console");
        System.out.println("══════════════════════════════════════════\n");
    }
}
