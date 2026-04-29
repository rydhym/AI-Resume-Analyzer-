package com.resumeai.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Persists each resume analysis result.
 * Stores scores and the full JSON result for history retrieval.
 */
@Entity
@Table(name = "analysis_records")
public class AnalysisRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private String fileName;

    private int overallScore;
    private int atsScore;
    private int matchScore;
    private boolean hasJob;

    @Column(length = 10000)
    private String resultJson; // Full AnalysisResult as JSON

    @Column(nullable = false)
    private LocalDateTime analyzedAt = LocalDateTime.now();

    // ── Constructors ──────────────────────────
    public AnalysisRecord() {}

    // ── Getters & Setters ─────────────────────
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }

    public int getOverallScore() { return overallScore; }
    public void setOverallScore(int overallScore) { this.overallScore = overallScore; }

    public int getAtsScore() { return atsScore; }
    public void setAtsScore(int atsScore) { this.atsScore = atsScore; }

    public int getMatchScore() { return matchScore; }
    public void setMatchScore(int matchScore) { this.matchScore = matchScore; }

    public boolean isHasJob() { return hasJob; }
    public void setHasJob(boolean hasJob) { this.hasJob = hasJob; }

    public String getResultJson() { return resultJson; }
    public void setResultJson(String resultJson) { this.resultJson = resultJson; }

    public LocalDateTime getAnalyzedAt() { return analyzedAt; }
    public void setAnalyzedAt(LocalDateTime analyzedAt) { this.analyzedAt = analyzedAt; }
}
