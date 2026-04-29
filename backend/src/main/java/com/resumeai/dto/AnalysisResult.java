package com.resumeai.dto;

import java.util.List;
import java.util.Map;

/**
 * Data Transfer Object for the complete resume analysis result.
 * This is the JSON structure returned to the frontend.
 */
public class AnalysisResult {
    private String candidateName;
    private int overallScore;
    private int atsScore;
    private int matchScore;
    private boolean hasJob;
    private Map<String, Integer> sections;
    private List<String> detectedSkills;
    private List<String> missingSkills;
    private List<Suggestion> suggestions;
    private String summary;

    // ── Constructors ──────────────────────────
    public AnalysisResult() {}

    // ── Getters & Setters ─────────────────────
    public String getCandidateName() { return candidateName; }
    public void setCandidateName(String candidateName) { this.candidateName = candidateName; }

    public int getOverallScore() { return overallScore; }
    public void setOverallScore(int overallScore) { this.overallScore = overallScore; }

    public int getAtsScore() { return atsScore; }
    public void setAtsScore(int atsScore) { this.atsScore = atsScore; }

    public int getMatchScore() { return matchScore; }
    public void setMatchScore(int matchScore) { this.matchScore = matchScore; }

    public boolean isHasJob() { return hasJob; }
    public void setHasJob(boolean hasJob) { this.hasJob = hasJob; }

    public Map<String, Integer> getSections() { return sections; }
    public void setSections(Map<String, Integer> sections) { this.sections = sections; }

    public List<String> getDetectedSkills() { return detectedSkills; }
    public void setDetectedSkills(List<String> detectedSkills) { this.detectedSkills = detectedSkills; }

    public List<String> getMissingSkills() { return missingSkills; }
    public void setMissingSkills(List<String> missingSkills) { this.missingSkills = missingSkills; }

    public List<Suggestion> getSuggestions() { return suggestions; }
    public void setSuggestions(List<Suggestion> suggestions) { this.suggestions = suggestions; }

    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
}
