package com.resumeai.ai;

import com.resumeai.dto.AnalysisResult;
import com.resumeai.dto.Suggestion;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;

/**
 * Master Resume Analyzer — orchestrates the complete AI analysis pipeline.
 *
 * Pipeline:
 * 1. Extract text (Tika)
 * 2. Parse sections (SectionParser)
 * 3. Extract skills (SkillExtractor)
 * 4. Score ATS (ATSScorer)
 * 5. Match job description (JobMatcher / TF-IDF)
 * 6. Score individual sections
 * 7. Generate suggestions (SuggestionEngine)
 * 8. Compute overall score
 * 9. Build final AnalysisResult
 */
@Service
public class ResumeAnalyzer {

    private final TextExtractionService textExtractor;
    private final SectionParser sectionParser;
    private final SkillExtractor skillExtractor;
    private final ATSScorer atsScorer;
    private final JobMatcher jobMatcher;
    private final SuggestionEngine suggestionEngine;

    public ResumeAnalyzer(TextExtractionService textExtractor,
                          SectionParser sectionParser,
                          SkillExtractor skillExtractor,
                          ATSScorer atsScorer,
                          JobMatcher jobMatcher,
                          SuggestionEngine suggestionEngine) {
        this.textExtractor = textExtractor;
        this.sectionParser = sectionParser;
        this.skillExtractor = skillExtractor;
        this.atsScorer = atsScorer;
        this.jobMatcher = jobMatcher;
        this.suggestionEngine = suggestionEngine;
    }

    /**
     * Analyze a resume file with an optional job description.
     */
    public AnalysisResult analyze(MultipartFile file, String jobDescription) throws IOException {
        // 1. Extract text
        String text = textExtractor.extractText(file);
        if (text == null || text.trim().length() < 50) {
            throw new IOException("Could not extract enough text. Try a different file format.");
        }

        // 2. Parse into sections
        Map<String, String> sections = sectionParser.parse(text);

        // 3. Extract candidate name
        String candidateName = sectionParser.extractCandidateName(text);

        // 4. Extract skills
        List<String> detectedSkills = skillExtractor.extractSkills(text);

        // 5. Score ATS
        int atsScore = atsScorer.score(text, sections);

        // 6. Match job description
        boolean hasJob = jobDescription != null && !jobDescription.isBlank();
        JobMatcher.MatchResult matchResult = jobMatcher.match(text, jobDescription);
        int matchScore = hasJob ? matchResult.getScore() : 0;

        // 7. Find missing skills (from JD)
        List<String> missingSkills = hasJob
                ? skillExtractor.findMissingSkills(text, jobDescription)
                : Collections.emptyList();

        // 8. Score individual sections
        Map<String, Integer> sectionScores = scoreSections(sections, text);

        // 9. Generate suggestions
        List<Suggestion> suggestions = suggestionEngine.generate(
                sections, detectedSkills, missingSkills,
                atsScore, matchScore, hasJob);

        // 10. Compute overall score
        int overallScore = computeOverall(sectionScores, atsScore, matchScore, hasJob);

        // 11. Generate summary
        String summary = generateSummary(candidateName, detectedSkills, sections, overallScore);

        // Build result
        AnalysisResult result = new AnalysisResult();
        result.setCandidateName(candidateName);
        result.setOverallScore(overallScore);
        result.setAtsScore(atsScore);
        result.setMatchScore(matchScore);
        result.setHasJob(hasJob);
        result.setSections(sectionScores);
        result.setDetectedSkills(detectedSkills);
        result.setMissingSkills(missingSkills);
        result.setSuggestions(suggestions);
        result.setSummary(summary);

        return result;
    }

    /**
     * Score each resume section individually (0-100).
     */
    private Map<String, Integer> scoreSections(Map<String, String> sections, String fullText) {
        Map<String, Integer> scores = new LinkedHashMap<>();

        // Experience score
        String exp = sections.getOrDefault("experience", "");
        int expScore = 0;
        if (!exp.isBlank()) {
            expScore = 40; // Base
            int bulletCount = sectionParser.countBulletPoints(exp);
            expScore += Math.min(20, bulletCount * 4);
            if (exp.matches("(?s).*\\d+%.*")) expScore += 15;
            if (exp.split("\\n").length > 5) expScore += 10;
            if (exp.length() > 200) expScore += 15;
        }
        scores.put("experience", Math.min(100, expScore));

        // Education score
        String edu = sections.getOrDefault("education", "");
        int eduScore = 0;
        if (!edu.isBlank()) {
            eduScore = 50;
            String lower = edu.toLowerCase();
            if (lower.contains("bachelor") || lower.contains("master") ||
                lower.contains("b.tech") || lower.contains("degree")) eduScore += 20;
            if (lower.contains("gpa") || lower.contains("cgpa")) eduScore += 15;
            if (lower.matches("(?s).*\\d{4}.*")) eduScore += 15;
        }
        scores.put("education", Math.min(100, eduScore));

        // Skills score
        int skillScore = 0;
        String skills = sections.getOrDefault("skills", "");
        if (!skills.isBlank()) {
            String[] items = skills.split("[,;|•\\n]");
            long count = Arrays.stream(items).map(String::trim)
                    .filter(s -> !s.isBlank() && s.length() > 1).count();
            skillScore = (int) Math.min(100, 30 + count * 7);
        } else {
            // Check if skills are mentioned elsewhere
            skillScore = Math.min(60, detectedSkillCount(fullText) * 8);
        }
        scores.put("skills", skillScore);

        // Formatting score
        int formatScore = 50;
        if (sections.size() >= 4) formatScore += 15;
        if (!sectionParser.extractEmails(fullText).isEmpty()) formatScore += 10;
        if (!sectionParser.extractPhones(fullText).isEmpty()) formatScore += 10;
        int wordCount = fullText.split("\\s+").length;
        if (wordCount >= 200 && wordCount <= 800) formatScore += 15;
        scores.put("formatting", Math.min(100, formatScore));

        return scores;
    }

    private int detectedSkillCount(String text) {
        return skillExtractor.extractSkills(text).size();
    }

    /**
     * Compute weighted overall score.
     */
    private int computeOverall(Map<String, Integer> sectionScores,
                                int atsScore, int matchScore, boolean hasJob) {
        int sectionAvg = (int) sectionScores.values().stream()
                .mapToInt(Integer::intValue).average().orElse(0);

        if (hasJob) {
            // 40% sections + 30% ATS + 30% match
            return (int) (sectionAvg * 0.4 + atsScore * 0.3 + matchScore * 0.3);
        } else {
            // 55% sections + 45% ATS
            return (int) (sectionAvg * 0.55 + atsScore * 0.45);
        }
    }

    /**
     * Generate a professional summary of the candidate.
     */
    private String generateSummary(String name, List<String> skills,
                                    Map<String, String> sections, int score) {
        StringBuilder sb = new StringBuilder();
        sb.append(name);

        // Infer role from experience or skills
        if (sections.containsKey("experience")) {
            sb.append(" is a professional with documented work experience.");
        } else {
            sb.append(" appears to be an early-career candidate or recent graduate.");
        }

        if (!skills.isEmpty()) {
            sb.append(" Key technical competencies include ");
            sb.append(String.join(", ", skills.subList(0, Math.min(5, skills.size()))));
            sb.append(".");
        }

        if (score >= 70) {
            sb.append(" The resume demonstrates strong alignment with industry standards.");
        } else if (score >= 45) {
            sb.append(" The resume has a solid foundation but could benefit from targeted improvements.");
        } else {
            sb.append(" The resume needs significant improvements in structure and content to be competitive.");
        }

        return sb.toString();
    }
}
