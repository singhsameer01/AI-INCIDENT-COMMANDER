package com.incidentcommander.ai.domain.service;

import java.util.List;
import java.util.Map;

/**
 * Pure domain service that assembles a context document from telemetry sections and RAG results,
 * applying a priority-weighted token budget to stay within model context limits.
 * No Spring annotations — testable without a Spring context.
 */
public class ContextDocumentBuilder {

    private static final int CHARS_PER_TOKEN = 4;

    /**
     * Builds a context string by concatenating telemetry sections first, then RAG documents,
     * stopping when the approximate token count (chars / 4) would exceed {@code maxTokens}.
     *
     * @param telemetrySections ordered map of section name -> content
     * @param ragDocuments      list of RAG document snippets
     * @param maxTokens         upper bound on approximate token count
     * @return assembled context string, possibly truncated
     */
    public String buildContext(Map<String, String> telemetrySections,
                               List<String> ragDocuments,
                               int maxTokens) {

        StringBuilder sb = new StringBuilder();
        int usedChars = 0;
        int charBudget = maxTokens * CHARS_PER_TOKEN;

        // Priority 1: telemetry sections
        if (telemetrySections != null) {
            for (Map.Entry<String, String> entry : telemetrySections.entrySet()) {
                String section = "## " + entry.getKey() + "\n" + entry.getValue() + "\n\n";
                if (usedChars + section.length() > charBudget) {
                    // Add as much as fits
                    int remaining = charBudget - usedChars;
                    if (remaining > 0) {
                        sb.append(section, 0, remaining);
                        usedChars = charBudget;
                    }
                    break;
                }
                sb.append(section);
                usedChars += section.length();
            }
        }

        // Priority 2: RAG documents
        if (ragDocuments != null && usedChars < charBudget) {
            sb.append("## Knowledge Base Context\n");
            usedChars += 26; // header length
            for (String doc : ragDocuments) {
                if (doc == null) continue;
                String entry = "- " + doc + "\n";
                if (usedChars + entry.length() > charBudget) {
                    int remaining = charBudget - usedChars;
                    if (remaining > 2) {
                        sb.append(entry, 0, remaining);
                    }
                    break;
                }
                sb.append(entry);
                usedChars += entry.length();
            }
        }

        return sb.toString();
    }
}
