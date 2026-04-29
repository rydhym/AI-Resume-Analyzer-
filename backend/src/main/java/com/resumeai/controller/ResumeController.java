package com.resumeai.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeai.ai.ResumeAnalyzer;
import com.resumeai.dto.AnalysisResult;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

/**
 * Resume analysis REST controller.
 * All endpoints are public (no auth required).
 */
@RestController
@RequestMapping("/api")
public class ResumeController {

    private final ResumeAnalyzer resumeAnalyzer;
    private final ObjectMapper objectMapper;

    public ResumeController(ResumeAnalyzer resumeAnalyzer,
                            ObjectMapper objectMapper) {
        this.resumeAnalyzer = resumeAnalyzer;
        this.objectMapper = objectMapper;
    }

    /**
     * POST /api/analyze
     * Upload resume file + optional job description → get analysis.
     */
    @PostMapping("/analyze")
    public ResponseEntity<?> analyze(
            @RequestParam("resume") MultipartFile file,
            @RequestParam(value = "jobDescription", required = false) String jobDescription) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "No resume file uploaded."));
            }

            // Validate file type
            String contentType = file.getContentType();
            String fileName = file.getOriginalFilename();
            if (contentType == null || (!contentType.contains("pdf") &&
                    !contentType.contains("text") &&
                    !contentType.contains("wordprocessing") &&
                    (fileName == null || !fileName.endsWith(".txt")))) {
                return ResponseEntity.badRequest()
                        .body(Map.of("error", "Only PDF, TXT, and DOCX files are supported."));
            }

            // Run analysis
            AnalysisResult result = resumeAnalyzer.analyze(file, jobDescription);

            return ResponseEntity.ok(Map.of("success", true, "data", result));

        } catch (Exception e) {
            System.err.println("Analysis error: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500)
                    .body(Map.of("error", e.getMessage() != null
                            ? e.getMessage() : "Analysis failed. Please try again."));
        }
    }

    /**
     * GET /api/health
     * Health check endpoint.
     */
    @GetMapping("/health")
    public ResponseEntity<?> health() {
        return ResponseEntity.ok(Map.of(
                "status", "ok",
                "timestamp", java.time.Instant.now().toString(),
                "engine", "Java AI Resume Analyzer v1.0"
        ));
    }
}
