package com.resumeai.ai;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses resume text into logical sections using regex pattern matching.
 * Handles common section header variations found in real-world resumes.
 */
@Service
public class SectionParser {

    /**
     * Common section header patterns (case-insensitive).
     * Maps SectionType to regex patterns that match typical headers.
     */
    private static final Map<String, List<String>> SECTION_PATTERNS = new LinkedHashMap<>();

    static {
        SECTION_PATTERNS.put("contact", List.of(
                "contact\\s*info(?:rmation)?", "personal\\s*(?:info(?:rmation)?|details)"
        ));
        SECTION_PATTERNS.put("summary", List.of(
                "summary", "objective", "profile", "about\\s*me",
                "professional\\s*summary", "career\\s*(?:summary|objective)"
        ));
        SECTION_PATTERNS.put("experience", List.of(
                "(?:work|professional|employment)\\s*(?:experience|history)",
                "experience", "work\\s*history", "employment"
        ));
        SECTION_PATTERNS.put("education", List.of(
                "education(?:al)?\\s*(?:background|qualifications|history)?",
                "academic\\s*(?:background|qualifications)"
        ));
        SECTION_PATTERNS.put("skills", List.of(
                "(?:technical|core|key|professional)?\\s*skills",
                "competenc(?:ies|es)", "technologies", "tools\\s*(?:&|and)\\s*technologies",
                "areas\\s*of\\s*expertise"
        ));
        SECTION_PATTERNS.put("projects", List.of(
                "projects", "personal\\s*projects", "academic\\s*projects",
                "key\\s*projects", "notable\\s*projects"
        ));
        SECTION_PATTERNS.put("certifications", List.of(
                "certifications?", "licenses?\\s*(?:&|and)?\\s*certifications?",
                "professional\\s*certifications?"
        ));
        SECTION_PATTERNS.put("achievements", List.of(
                "achievements?", "awards?", "honors?",
                "awards?\\s*(?:&|and)?\\s*(?:achievements?|honors?)"
        ));
    }

    /**
     * Parse resume text into sections.
     *
     * @param text full resume text
     * @return map of section name to section content
     */
    public Map<String, String> parse(String text) {
        Map<String, String> sections = new LinkedHashMap<>();
        if (text == null || text.isBlank()) return sections;

        String[] lines = text.split("\\n");
        List<SectionBoundary> boundaries = new ArrayList<>();

        // Find all section header positions
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) continue;

            String sectionType = identifySectionHeader(line);
            if (sectionType != null) {
                boundaries.add(new SectionBoundary(sectionType, i));
            }
        }

        // If no sections found, treat entire text as "content"
        if (boundaries.isEmpty()) {
            sections.put("content", text);
            return sections;
        }

        // Extract content between boundaries
        // Content before first section is "header" (usually contact info)
        if (boundaries.get(0).lineIndex > 0) {
            StringBuilder header = new StringBuilder();
            for (int i = 0; i < boundaries.get(0).lineIndex; i++) {
                header.append(lines[i]).append("\n");
            }
            sections.put("contact", header.toString().trim());
        }

        for (int i = 0; i < boundaries.size(); i++) {
            int startLine = boundaries.get(i).lineIndex + 1; // Skip the header line
            int endLine = (i + 1 < boundaries.size())
                    ? boundaries.get(i + 1).lineIndex
                    : lines.length;

            StringBuilder content = new StringBuilder();
            for (int j = startLine; j < endLine; j++) {
                content.append(lines[j]).append("\n");
            }

            String sectionContent = content.toString().trim();
            if (!sectionContent.isEmpty()) {
                sections.put(boundaries.get(i).type, sectionContent);
            }
        }

        return sections;
    }

    /**
     * Check if a line is a section header.
     * Section headers are typically short lines (< 50 chars) with specific keywords.
     */
    private String identifySectionHeader(String line) {
        // Remove common formatting: dashes, equals, colons, pipes
        String cleaned = line.replaceAll("[-=|:_*#>]+", "").trim();

        // Section headers are typically short
        if (cleaned.length() > 50 || cleaned.length() < 3) return null;

        // Check against known patterns
        for (Map.Entry<String, List<String>> entry : SECTION_PATTERNS.entrySet()) {
            for (String pattern : entry.getValue()) {
                Pattern p = Pattern.compile("^\\s*" + pattern + "\\s*$",
                        Pattern.CASE_INSENSITIVE);
                if (p.matcher(cleaned).matches()) {
                    return entry.getKey();
                }
            }
        }

        return null;
    }

    /**
     * Count the number of bullet points in a section.
     */
    public int countBulletPoints(String sectionContent) {
        if (sectionContent == null) return 0;
        int count = 0;
        for (String line : sectionContent.split("\\n")) {
            String trimmed = line.trim();
            if (trimmed.startsWith("-") || trimmed.startsWith("*") ||
                    trimmed.startsWith("•") || trimmed.matches("^\\d+\\.\\s.*")) {
                count++;
            }
        }
        return count;
    }

    /**
     * Extract email addresses from text.
     */
    public List<String> extractEmails(String text) {
        List<String> emails = new ArrayList<>();
        Pattern p = Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");
        Matcher m = p.matcher(text);
        while (m.find()) emails.add(m.group());
        return emails;
    }

    /**
     * Extract phone numbers from text.
     */
    public List<String> extractPhones(String text) {
        List<String> phones = new ArrayList<>();
        Pattern p = Pattern.compile("(?:\\+?\\d{1,3}[-.\\s]?)?\\(?\\d{2,4}\\)?[-.\\s]?\\d{3,4}[-.\\s]?\\d{3,4}");
        Matcher m = p.matcher(text);
        while (m.find()) phones.add(m.group().trim());
        return phones;
    }

    /**
     * Detect the candidate's name from the top of the resume.
     * Assumes the name is one of the first non-empty lines.
     */
    public String extractCandidateName(String text) {
        String[] lines = text.split("\\n");
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) continue;
            // Skip lines that look like contact info
            if (trimmed.contains("@") || trimmed.matches(".*\\d{5,}.*")) continue;
            // Skip very long lines (likely paragraphs)
            if (trimmed.length() > 40) continue;
            // Skip lines that match section headers
            if (identifySectionHeader(trimmed) != null) continue;
            // Likely a name: short, no numbers, at the top
            if (trimmed.matches("^[A-Za-z\\s.'-]+$") && trimmed.split("\\s+").length <= 5) {
                return trimmed;
            }
        }
        return "Candidate";
    }

    // ── Inner class ──────────────────────────────────
    private static class SectionBoundary {
        String type;
        int lineIndex;

        SectionBoundary(String type, int lineIndex) {
            this.type = type;
            this.lineIndex = lineIndex;
        }
    }
}
