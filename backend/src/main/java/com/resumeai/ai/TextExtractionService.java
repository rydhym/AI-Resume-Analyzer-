package com.resumeai.ai;

import org.apache.tika.Tika;
import org.apache.tika.exception.TikaException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * Extracts clean text from uploaded resume files (PDF, DOCX, TXT).
 * Uses Apache Tika for format-agnostic text extraction.
 */
@Service
public class TextExtractionService {

    private final Tika tika = new Tika();

    /**
     * Extract text content from a resume file.
     * Supports PDF, DOCX, and TXT formats.
     *
     * @param file the uploaded file
     * @return extracted text, cleaned and normalized
     * @throws IOException if file cannot be read
     */
    public String extractText(MultipartFile file) throws IOException {
        try {
            String raw = tika.parseToString(file.getInputStream());
            return cleanText(raw);
        } catch (TikaException e) {
            throw new IOException("Failed to parse file: " + e.getMessage(), e);
        }
    }

    /**
     * Clean extracted text by normalizing whitespace and removing artifacts.
     */
    private String cleanText(String raw) {
        if (raw == null) return "";

        return raw
                // Replace multiple blank lines with single newline
                .replaceAll("\\n{3,}", "\n\n")
                // Replace tabs with spaces
                .replaceAll("\\t", "  ")
                // Remove non-printable characters (except newlines)
                .replaceAll("[^\\x20-\\x7E\\n]", " ")
                // Collapse multiple spaces into one
                .replaceAll(" {2,}", " ")
                // Trim each line
                .lines()
                .map(String::trim)
                .filter(line -> !line.isEmpty())
                .reduce((a, b) -> a + "\n" + b)
                .orElse("")
                .trim();
    }
}
