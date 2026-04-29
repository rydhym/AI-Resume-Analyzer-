package com.resumeai.ai;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Job Description Matcher using TF-IDF and Cosine Similarity.
 *
 * Implements the full TF-IDF (Term Frequency - Inverse Document Frequency) algorithm
 * from scratch in Java to compute semantic similarity between a resume and a job description.
 *
 * Algorithm:
 * 1. Tokenize and preprocess both documents (lowercase, remove stopwords, stem)
 * 2. Build TF-IDF vectors for each document
 * 3. Compute cosine similarity between the vectors
 * 4. Scale to 0-100 match score
 */
@Service
public class JobMatcher {

    /** Common English stopwords to exclude from analysis */
    private static final Set<String> STOPWORDS = Set.of(
            "a", "an", "the", "and", "or", "but", "in", "on", "at", "to", "for",
            "of", "with", "by", "from", "as", "is", "was", "are", "were", "be",
            "been", "being", "have", "has", "had", "do", "does", "did", "will",
            "would", "could", "should", "may", "might", "can", "shall", "not",
            "no", "nor", "so", "if", "then", "than", "that", "this", "these",
            "those", "it", "its", "i", "me", "my", "we", "our", "you", "your",
            "he", "she", "they", "them", "his", "her", "their", "what", "which",
            "who", "whom", "how", "when", "where", "why", "all", "each", "every",
            "both", "few", "more", "most", "some", "any", "such", "only", "own",
            "same", "also", "just", "about", "above", "after", "again", "into",
            "up", "down", "out", "off", "over", "under", "very", "too"
    );

    /**
     * Match a resume against a job description.
     *
     * @param resumeText the resume text
     * @param jobDescription the job description text
     * @return MatchResult with score (0-100) and matched/missing keywords
     */
    public MatchResult match(String resumeText, String jobDescription) {
        if (jobDescription == null || jobDescription.isBlank()) {
            return new MatchResult(0, Collections.emptyList(), Collections.emptyList());
        }

        // Tokenize both documents
        List<String> resumeTokens = tokenize(resumeText);
        List<String> jdTokens = tokenize(jobDescription);

        if (resumeTokens.isEmpty() || jdTokens.isEmpty()) {
            return new MatchResult(0, Collections.emptyList(), Collections.emptyList());
        }

        // Build vocabulary (union of all unique terms)
        Set<String> vocabulary = new LinkedHashSet<>();
        vocabulary.addAll(resumeTokens);
        vocabulary.addAll(jdTokens);

        // Compute term frequency maps
        Map<String, Double> resumeTF = computeTF(resumeTokens);
        Map<String, Double> jdTF = computeTF(jdTokens);

        // Compute IDF across both documents
        Map<String, Double> idf = computeIDF(vocabulary, resumeTokens, jdTokens);

        // Build TF-IDF vectors
        Map<String, Double> resumeVector = computeTFIDF(resumeTF, idf);
        Map<String, Double> jdVector = computeTFIDF(jdTF, idf);

        // Compute cosine similarity
        double similarity = cosineSimilarity(resumeVector, jdVector, vocabulary);

        // Scale to 0-100 (cosine similarity tends to be low for documents, so we scale up)
        int score = (int) Math.min(100, Math.round(similarity * 200));

        // Find matched and missing keywords
        Set<String> jdKeywords = getKeywords(jdTF, 15);
        List<String> matched = jdKeywords.stream()
                .filter(resumeTF::containsKey)
                .limit(10)
                .collect(Collectors.toList());
        List<String> missing = jdKeywords.stream()
                .filter(k -> !resumeTF.containsKey(k))
                .limit(8)
                .collect(Collectors.toList());

        return new MatchResult(score, matched, missing);
    }

    /**
     * Tokenize text: lowercase, split on non-alphanumeric, remove stopwords, filter short tokens.
     */
    private List<String> tokenize(String text) {
        return Arrays.stream(text.toLowerCase().split("[^a-zA-Z0-9#+.]+"))
                .map(String::trim)
                .filter(t -> t.length() > 2)
                .filter(t -> !STOPWORDS.contains(t))
                .filter(t -> !t.matches("^\\d+$")) // Remove pure numbers
                .collect(Collectors.toList());
    }

    /**
     * Compute Term Frequency: count of each term / total terms in document.
     */
    private Map<String, Double> computeTF(List<String> tokens) {
        Map<String, Long> counts = tokens.stream()
                .collect(Collectors.groupingBy(t -> t, Collectors.counting()));
        double total = tokens.size();
        Map<String, Double> tf = new HashMap<>();
        counts.forEach((term, count) -> tf.put(term, count / total));
        return tf;
    }

    /**
     * Compute Inverse Document Frequency across the two documents.
     * IDF(t) = log(totalDocs / docsContainingTerm)
     */
    private Map<String, Double> computeIDF(Set<String> vocabulary,
                                            List<String> doc1Tokens,
                                            List<String> doc2Tokens) {
        Set<String> doc1Set = new HashSet<>(doc1Tokens);
        Set<String> doc2Set = new HashSet<>(doc2Tokens);
        double totalDocs = 2.0;

        Map<String, Double> idf = new HashMap<>();
        for (String term : vocabulary) {
            int docCount = 0;
            if (doc1Set.contains(term)) docCount++;
            if (doc2Set.contains(term)) docCount++;
            idf.put(term, Math.log(totalDocs / (docCount + 1)) + 1);
        }
        return idf;
    }

    /**
     * Compute TF-IDF vector: TF * IDF for each term.
     */
    private Map<String, Double> computeTFIDF(Map<String, Double> tf,
                                              Map<String, Double> idf) {
        Map<String, Double> tfidf = new HashMap<>();
        tf.forEach((term, tfVal) -> {
            double idfVal = idf.getOrDefault(term, 1.0);
            tfidf.put(term, tfVal * idfVal);
        });
        return tfidf;
    }

    /**
     * Compute cosine similarity between two TF-IDF vectors.
     * similarity = (A · B) / (|A| * |B|)
     */
    private double cosineSimilarity(Map<String, Double> vecA,
                                     Map<String, Double> vecB,
                                     Set<String> vocabulary) {
        double dotProduct = 0.0;
        double magnitudeA = 0.0;
        double magnitudeB = 0.0;

        for (String term : vocabulary) {
            double a = vecA.getOrDefault(term, 0.0);
            double b = vecB.getOrDefault(term, 0.0);
            dotProduct += a * b;
            magnitudeA += a * a;
            magnitudeB += b * b;
        }

        magnitudeA = Math.sqrt(magnitudeA);
        magnitudeB = Math.sqrt(magnitudeB);

        if (magnitudeA == 0 || magnitudeB == 0) return 0.0;

        return dotProduct / (magnitudeA * magnitudeB);
    }

    /**
     * Get top N keywords from a TF map (highest frequency terms).
     */
    private Set<String> getKeywords(Map<String, Double> tf, int limit) {
        return tf.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    // ── Result class ──────────────────────────────────
    public static class MatchResult {
        private final int score;
        private final List<String> matchedKeywords;
        private final List<String> missingKeywords;

        public MatchResult(int score, List<String> matchedKeywords, List<String> missingKeywords) {
            this.score = score;
            this.matchedKeywords = matchedKeywords;
            this.missingKeywords = missingKeywords;
        }

        public int getScore() { return score; }
        public List<String> getMatchedKeywords() { return matchedKeywords; }
        public List<String> getMissingKeywords() { return missingKeywords; }
    }
}
