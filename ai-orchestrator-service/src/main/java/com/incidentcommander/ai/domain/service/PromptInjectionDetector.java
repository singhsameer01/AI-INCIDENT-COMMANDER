package com.incidentcommander.ai.domain.service;

/**
 * Pure domain service for detecting prompt injection attacks.
 * No Spring annotations — testable without a Spring context.
 */
public class PromptInjectionDetector {

    private final String[] blockedPatterns;

    public PromptInjectionDetector(String[] blockedPatterns) {
        this.blockedPatterns = blockedPatterns != null ? blockedPatterns.clone() : new String[0];
    }

    /**
     * Returns {@code true} if the given text contains any blocked injection pattern.
     * Matching is case-insensitive.
     *
     * @param text the user-supplied text to inspect
     * @return {@code true} if an injection attempt is detected
     */
    public boolean isInjectionAttempt(String text) {
        if (text == null || text.isBlank()) {
            return false;
        }
        String lowerText = text.toLowerCase();
        for (String pattern : blockedPatterns) {
            if (pattern != null && lowerText.contains(pattern.toLowerCase())) {
                return true;
            }
        }
        return false;
    }
}
