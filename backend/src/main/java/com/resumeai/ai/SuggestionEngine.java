package com.resumeai.ai;

import com.resumeai.dto.Suggestion;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Rule-based Suggestion Engine.
 * Generates actionable TIP/WARN/GAP suggestions based on analysis.
 */
@Service
public class SuggestionEngine {

    public List<Suggestion> generate(Map<String, String> sections,
                                      List<String> detectedSkills,
                                      List<String> missingSkills,
                                      int atsScore, int matchScore, boolean hasJob) {
        List<Suggestion> suggestions = new ArrayList<>();

        // Section completeness
        if (!sections.containsKey("summary"))
            suggestions.add(new Suggestion("warn", "Add a Professional Summary at the top. Recruiters spend 6-7 seconds on initial scan."));
        if (!sections.containsKey("projects"))
            suggestions.add(new Suggestion("miss", "Missing Projects section — essential for student resumes. Add 2-3 projects with technologies and outcomes."));
        if (!sections.containsKey("experience"))
            suggestions.add(new Suggestion("miss", "No Experience section found. Add internships, part-time work, or volunteer experience."));
        if (!sections.containsKey("certifications") && !sections.containsKey("achievements"))
            suggestions.add(new Suggestion("tip", "Consider adding Certifications or Achievements to stand out. Online certs from Coursera, AWS, or Google help."));

        // Skills
        if (detectedSkills.size() >= 10)
            suggestions.add(new Suggestion("tip", "Strong skills section with " + detectedSkills.size() + " skills. Consider organizing by category (Languages, Frameworks, Tools)."));
        else if (detectedSkills.size() < 5)
            suggestions.add(new Suggestion("warn", "Only " + detectedSkills.size() + " skills detected. ATS relies on keyword matching — add more relevant skills."));

        if (missingSkills != null && missingSkills.size() >= 3)
            suggestions.add(new Suggestion("miss", "Missing " + missingSkills.size() + " key skills from job description: " +
                    String.join(", ", missingSkills.subList(0, Math.min(4, missingSkills.size()))) + ". Add these if applicable."));

        // Experience quality
        String exp = sections.getOrDefault("experience", "");
        if (!exp.isBlank()) {
            boolean hasMetrics = Pattern.compile("\\d+%|\\$[\\d,]+|\\d+\\+?\\s*(users?|clients?|projects?)")
                    .matcher(exp.toLowerCase()).find();
            if (!hasMetrics)
                suggestions.add(new Suggestion("warn", "Experience lacks metrics. Use numbers: 'Improved performance by 30%' or 'Managed team of 5'."));

            long bullets = Arrays.stream(exp.split("\\n")).map(String::trim)
                    .filter(l -> l.startsWith("-") || l.startsWith("*") || l.startsWith("•")).count();
            if (bullets < 3)
                suggestions.add(new Suggestion("warn", "Use bullet points for experience. Each role should have 3-5 bullets starting with action verbs."));
        }

        // Education
        String edu = sections.getOrDefault("education", "");
        if (edu.isBlank())
            suggestions.add(new Suggestion("miss", "No Education section. Include degree, university, year, and relevant coursework."));

        // Length
        String fullText = String.join(" ", sections.values());
        int words = fullText.split("\\s+").length;
        if (words < 150)
            suggestions.add(new Suggestion("warn", "Resume too short (" + words + " words). Aim for 300-600 words."));
        else if (words > 1000)
            suggestions.add(new Suggestion("warn", "Resume quite long (" + words + " words). Keep to 1-2 pages."));

        // ATS
        if (atsScore >= 75)
            suggestions.add(new Suggestion("tip", "Excellent ATS compatibility (" + atsScore + "/100). Well-structured for automated parsing."));
        else if (atsScore < 45)
            suggestions.add(new Suggestion("warn", "Low ATS score (" + atsScore + "/100). Use standard headers, add keywords, use clean single-column format."));

        // Job match
        if (hasJob && matchScore >= 70)
            suggestions.add(new Suggestion("tip", "Strong job match (" + matchScore + "/100). Fine-tune by mirroring exact phrases from posting."));
        else if (hasJob && matchScore < 40)
            suggestions.add(new Suggestion("miss", "Low job match (" + matchScore + "/100). Tailor resume with keywords from the job description."));

        // LinkedIn/GitHub
        if (!fullText.toLowerCase().contains("linkedin") && !fullText.toLowerCase().contains("github"))
            suggestions.add(new Suggestion("tip", "Add LinkedIn and/or GitHub links. Recruiters check these for professional presence."));

        return suggestions.stream().limit(8).collect(Collectors.toList());
    }
}
