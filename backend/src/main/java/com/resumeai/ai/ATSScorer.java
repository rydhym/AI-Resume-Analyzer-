package com.resumeai.ai;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * ATS (Applicant Tracking System) Compatibility Scorer.
 * 
 * Uses a weighted rule-based engine to evaluate how well a resume
 * would perform when parsed by automated ATS software.
 * 
 * Scoring Rubric (0-100):
 * - Contact Information:     10 pts
 * - Section Structure:       15 pts
 * - Skills Section:          15 pts
 * - Experience Quality:      20 pts
 * - Education Present:       10 pts
 * - Formatting/Parseability: 10 pts
 * - Action Verbs Usage:      10 pts
 * - Resume Length:            5 pts
 * - Date Formats:             5 pts
 */
@Service
public class ATSScorer {

    /** Strong action verbs that ATS systems look for */
    private static final Set<String> ACTION_VERBS = Set.of(
            "achieved", "administered", "analyzed", "built", "collaborated",
            "conducted", "created", "delivered", "designed", "developed",
            "directed", "enhanced", "established", "executed", "generated",
            "implemented", "improved", "increased", "initiated", "launched",
            "led", "managed", "optimized", "orchestrated", "organized",
            "performed", "planned", "produced", "reduced", "resolved",
            "restructured", "revamped", "spearheaded", "streamlined",
            "supervised", "trained", "transformed", "utilized"
    );

    /**
     * Score a resume for ATS compatibility.
     *
     * @param fullText the complete resume text
     * @param sections parsed sections from SectionParser
     * @return ATS score 0-100
     */
    public int score(String fullText, Map<String, String> sections) {
        int totalScore = 0;

        totalScore += scoreContactInfo(fullText);         // 10 pts
        totalScore += scoreSectionStructure(sections);     // 15 pts
        totalScore += scoreSkillsSection(sections);        // 15 pts
        totalScore += scoreExperienceQuality(sections);    // 20 pts
        totalScore += scoreEducation(sections);            // 10 pts
        totalScore += scoreFormatting(fullText);            // 10 pts
        totalScore += scoreActionVerbs(fullText);          // 10 pts
        totalScore += scoreResumeLength(fullText);         // 5 pts
        totalScore += scoreDateFormats(fullText);          // 5 pts

        return Math.min(100, Math.max(0, totalScore));
    }

    // ── Contact Information (10 pts) ───────────────────
    private int scoreContactInfo(String text) {
        int score = 0;
        // Email present
        if (Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}")
                .matcher(text).find()) {
            score += 4;
        }
        // Phone number present
        if (Pattern.compile("\\(?\\d{3,4}\\)?[-.\\s]?\\d{3,4}[-.\\s]?\\d{3,4}")
                .matcher(text).find()) {
            score += 3;
        }
        // LinkedIn or URL present
        if (text.toLowerCase().contains("linkedin") ||
                Pattern.compile("https?://[^\\s]+").matcher(text).find()) {
            score += 3;
        }
        return Math.min(10, score);
    }

    // ── Section Structure (15 pts) ─────────────────────
    private int scoreSectionStructure(Map<String, String> sections) {
        int score = 0;
        // Key sections present
        if (sections.containsKey("experience")) score += 4;
        if (sections.containsKey("education")) score += 3;
        if (sections.containsKey("skills")) score += 3;
        if (sections.containsKey("summary") || sections.containsKey("contact")) score += 2;
        if (sections.containsKey("projects")) score += 2;
        if (sections.containsKey("certifications") || sections.containsKey("achievements")) score += 1;
        return Math.min(15, score);
    }

    // ── Skills Section (15 pts) ────────────────────────
    private int scoreSkillsSection(Map<String, String> sections) {
        String skillsContent = sections.getOrDefault("skills", "");
        if (skillsContent.isBlank()) return 0;

        // Count individual skill items (comma-separated, bullet points, etc.)
        String[] items = skillsContent.split("[,;|•\\n]");
        long skillCount = Arrays.stream(items)
                .map(String::trim)
                .filter(s -> !s.isBlank() && s.length() > 1)
                .count();

        if (skillCount >= 10) return 15;
        if (skillCount >= 7) return 12;
        if (skillCount >= 5) return 9;
        if (skillCount >= 3) return 6;
        return 3;
    }

    // ── Experience Quality (20 pts) ────────────────────
    private int scoreExperienceQuality(Map<String, String> sections) {
        String exp = sections.getOrDefault("experience", "");
        if (exp.isBlank()) return 0;

        int score = 5; // Base score for having experience section

        // Check for quantifiable achievements (numbers, percentages, dollar amounts)
        Matcher quantMatcher = Pattern.compile("\\d+%|\\$[\\d,]+|\\d+\\+?\\s*(years?|months?|projects?|clients?|users?|team)")
                .matcher(exp.toLowerCase());
        int quantCount = 0;
        while (quantMatcher.find()) quantCount++;

        if (quantCount >= 3) score += 8;
        else if (quantCount >= 1) score += 4;

        // Check for bullet points (structured content)
        String[] lines = exp.split("\\n");
        long bulletCount = Arrays.stream(lines)
                .map(String::trim)
                .filter(l -> l.startsWith("-") || l.startsWith("*") ||
                        l.startsWith("•") || l.matches("^\\d+\\.\\s.*"))
                .count();

        if (bulletCount >= 5) score += 5;
        else if (bulletCount >= 2) score += 3;

        // Check for dates (shows timeline)
        if (Pattern.compile("\\d{4}").matcher(exp).find()) score += 2;

        return Math.min(20, score);
    }

    // ── Education (10 pts) ─────────────────────────────
    private int scoreEducation(Map<String, String> sections) {
        String edu = sections.getOrDefault("education", "");
        if (edu.isBlank()) return 0;

        int score = 5; // Base for having education
        String lower = edu.toLowerCase();

        // Degree mentioned
        if (lower.contains("bachelor") || lower.contains("master") ||
                lower.contains("b.tech") || lower.contains("m.tech") ||
                lower.contains("b.sc") || lower.contains("m.sc") ||
                lower.contains("b.e") || lower.contains("mba") ||
                lower.contains("ph.d") || lower.contains("degree")) {
            score += 3;
        }

        // GPA or CGPA mentioned
        if (lower.contains("gpa") || lower.contains("cgpa") || lower.contains("percentage")) {
            score += 2;
        }

        return Math.min(10, score);
    }

    // ── Formatting (10 pts) ────────────────────────────
    private int scoreFormatting(String text) {
        int score = 5; // Base

        // Consistent line lengths (not all over the place)
        String[] lines = text.split("\\n");
        if (lines.length > 5) score += 2;

        // No excessive special characters (images, tables break ATS)
        long specialChars = text.chars()
                .filter(c -> c > 127 || c == '|' || c == '~' || c == '^')
                .count();
        if (specialChars < text.length() * 0.02) score += 3;

        return Math.min(10, score);
    }

    // ── Action Verbs (10 pts) ──────────────────────────
    private int scoreActionVerbs(String text) {
        String lower = text.toLowerCase();
        long count = ACTION_VERBS.stream()
                .filter(verb -> {
                    int idx = lower.indexOf(verb);
                    if (idx < 0) return false;
                    // Word boundary check
                    boolean startOk = (idx == 0) || !Character.isLetter(lower.charAt(idx - 1));
                    int endIdx = idx + verb.length();
                    boolean endOk = (endIdx >= lower.length()) || !Character.isLetter(lower.charAt(endIdx));
                    return startOk && endOk;
                })
                .count();

        if (count >= 8) return 10;
        if (count >= 5) return 7;
        if (count >= 3) return 5;
        if (count >= 1) return 3;
        return 0;
    }

    // ── Resume Length (5 pts) ──────────────────────────
    private int scoreResumeLength(String text) {
        int wordCount = text.split("\\s+").length;

        // Ideal: 300-800 words (1-2 pages)
        if (wordCount >= 300 && wordCount <= 800) return 5;
        if (wordCount >= 200 && wordCount <= 1000) return 3;
        if (wordCount >= 100) return 2;
        return 1;
    }

    // ── Date Formats (5 pts) ──────────────────────────
    private int scoreDateFormats(String text) {
        // Check for properly formatted dates
        Pattern datePattern = Pattern.compile(
                "(?:Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)[a-z]*\\.?\\s+\\d{4}" +
                        "|\\d{1,2}/\\d{4}" +
                        "|\\d{4}\\s*[-–]\\s*(?:Present|Current|\\d{4})",
                Pattern.CASE_INSENSITIVE);
        Matcher m = datePattern.matcher(text);
        int dateCount = 0;
        while (m.find()) dateCount++;

        if (dateCount >= 3) return 5;
        if (dateCount >= 1) return 3;
        return 0;
    }
}
