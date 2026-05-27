package com.incidentcommander.ai.domain.service;

/**
 * Pure domain service that calibrates raw AI confidence scores based on evidence quality.
 * No Spring annotations — testable without a Spring context.
 */
public class ConfidenceCalibrationService {

    /**
     * Adjusts raw AI confidence downward when evidence is sparse or RAG retrieval failed.
     *
     * <ul>
     *   <li>If {@code evidenceCount < 3}: reduce by 20%</li>
     *   <li>If {@code ragDocumentsFound == 0}: reduce by 10%</li>
     *   <li>Result is clamped to [0.0, 1.0]</li>
     * </ul>
     *
     * @param rawConfidence      confidence score from the model (0-1)
     * @param evidenceCount      number of evidence data points gathered
     * @param ragDocumentsFound  number of relevant knowledge documents retrieved
     * @return calibrated confidence score in [0.0, 1.0]
     */
    public double calibrate(double rawConfidence, int evidenceCount, int ragDocumentsFound) {
        double calibrated = rawConfidence;

        if (evidenceCount < 3) {
            calibrated -= 0.20;
        }

        if (ragDocumentsFound == 0) {
            calibrated -= 0.10;
        }

        // Clamp to [0.0, 1.0]
        return Math.max(0.0, Math.min(1.0, calibrated));
    }
}
