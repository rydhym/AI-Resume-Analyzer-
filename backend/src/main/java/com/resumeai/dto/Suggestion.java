package com.resumeai.dto;

/**
 * Represents a single suggestion from the analysis engine.
 * Types: "tip" (positive), "warn" (moderate issue), "miss" (critical gap)
 */
public class Suggestion {
    private String type; // "tip", "warn", "miss"
    private String text;

    public Suggestion() {}

    public Suggestion(String type, String text) {
        this.type = type;
        this.text = text;
    }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
}
