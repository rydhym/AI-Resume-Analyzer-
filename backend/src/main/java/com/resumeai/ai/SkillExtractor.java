package com.resumeai.ai;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Extracts skills from resume text using a comprehensive dictionary-based approach.
 * Loads a skills database of 2000+ known skills and matches them against resume content.
 * Also identifies missing skills when compared to a job description.
 */
@Service
public class SkillExtractor {

    /** All known skills organized by category */
    private Map<String, List<String>> skillDatabase = new LinkedHashMap<>();

    /** Flat set of all skills (lowercase) for fast lookup */
    private Set<String> allSkillsLower = new HashSet<>();

    /** Map of lowercase skill → properly cased skill */
    private Map<String, String> skillCaseMap = new HashMap<>();

    @PostConstruct
    public void loadSkillDatabase() {
        try {
            ClassPathResource resource = new ClassPathResource("data/skills-database.json");
            InputStream is = resource.getInputStream();
            ObjectMapper mapper = new ObjectMapper();
            skillDatabase = mapper.readValue(is,
                    new TypeReference<LinkedHashMap<String, List<String>>>() {});

            // Build flat lookup structures
            for (List<String> skills : skillDatabase.values()) {
                for (String skill : skills) {
                    String lower = skill.toLowerCase();
                    allSkillsLower.add(lower);
                    skillCaseMap.put(lower, skill);
                }
            }

            System.out.println("[SkillExtractor] Loaded " + allSkillsLower.size() + " skills from database.");
        } catch (IOException e) {
            System.err.println("[SkillExtractor] Warning: Could not load skills database. Using defaults.");
            loadDefaultSkills();
        }
    }

    /**
     * Extract skills detected in the resume text.
     *
     * @param resumeText the full resume text
     * @return list of detected skill names (properly cased)
     */
    public List<String> extractSkills(String resumeText) {
        if (resumeText == null || resumeText.isBlank()) return Collections.emptyList();

        String textLower = resumeText.toLowerCase();
        Set<String> detected = new LinkedHashSet<>();

        // Match skills from database against resume text
        for (String skillLower : allSkillsLower) {
            if (containsSkill(textLower, skillLower)) {
                detected.add(skillCaseMap.get(skillLower));
            }
        }

        // Limit to top 14 skills (matching frontend expectation)
        return detected.stream().limit(14).collect(Collectors.toList());
    }

    /**
     * Find skills that are in the job description but NOT in the resume.
     *
     * @param resumeText the resume text
     * @param jobDescription the job description text
     * @return list of missing skills (up to 8)
     */
    public List<String> findMissingSkills(String resumeText, String jobDescription) {
        if (jobDescription == null || jobDescription.isBlank()) return Collections.emptyList();

        String resumeLower = resumeText.toLowerCase();
        String jdLower = jobDescription.toLowerCase();
        Set<String> missing = new LinkedHashSet<>();

        for (String skillLower : allSkillsLower) {
            // Skill is in JD but not in resume
            if (containsSkill(jdLower, skillLower) && !containsSkill(resumeLower, skillLower)) {
                missing.add(skillCaseMap.get(skillLower));
            }
        }

        return missing.stream().limit(8).collect(Collectors.toList());
    }

    /**
     * Check if text contains a skill, using word boundary matching
     * to avoid false positives (e.g., "Java" inside "JavaScript").
     */
    private boolean containsSkill(String textLower, String skillLower) {
        int idx = textLower.indexOf(skillLower);
        if (idx < 0) return false;

        // Check word boundaries
        boolean startOk = (idx == 0) || !Character.isLetterOrDigit(textLower.charAt(idx - 1));
        int endIdx = idx + skillLower.length();
        boolean endOk = (endIdx >= textLower.length()) ||
                !Character.isLetterOrDigit(textLower.charAt(endIdx));

        // Special case: "Java" should not match "JavaScript"
        if (skillLower.equals("java") && endIdx < textLower.length()
                && textLower.substring(endIdx).startsWith("script")) {
            return false;
        }

        return startOk && endOk;
    }

    /**
     * Get the total number of known skills in the database.
     */
    public int getDatabaseSize() {
        return allSkillsLower.size();
    }

    /**
     * Fallback: load a minimal set of common skills if the JSON file is missing.
     */
    private void loadDefaultSkills() {
        List<String> defaults = List.of(
                "Java", "Python", "JavaScript", "TypeScript", "C++", "C#", "Go", "Rust",
                "SQL", "HTML", "CSS", "React", "Angular", "Vue.js", "Node.js", "Spring Boot",
                "Django", "Flask", "Express", "MongoDB", "PostgreSQL", "MySQL", "Redis",
                "Docker", "Kubernetes", "AWS", "Azure", "GCP", "Git", "Linux",
                "REST API", "GraphQL", "Microservices", "CI/CD", "Agile", "Scrum",
                "Machine Learning", "Deep Learning", "Data Science", "TensorFlow",
                "Communication", "Leadership", "Problem Solving", "Teamwork"
        );
        for (String skill : defaults) {
            allSkillsLower.add(skill.toLowerCase());
            skillCaseMap.put(skill.toLowerCase(), skill);
        }
    }
}
