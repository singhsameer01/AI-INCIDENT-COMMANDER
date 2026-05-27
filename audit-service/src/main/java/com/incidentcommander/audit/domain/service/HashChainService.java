package com.incidentcommander.audit.domain.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;

/**
 * Pure domain service (no Spring annotations) that computes SHA-256
 * hash-chain entries for audit records.
 */
public class HashChainService {

    /**
     * Computes the SHA-256 hash for a new audit record, incorporating
     * the previous record's hash to form a tamper-evident chain.
     *
     * @param prevHash    hash of the previous record, or {@code null} for the genesis record
     * @param eventType   the event type
     * @param actorId     the acting identity
     * @param action      the action performed
     * @param occurredAt  when the event occurred
     * @param resourceId  the resource affected (may be {@code null})
     * @return hex-encoded SHA-256 hash string (64 characters)
     */
    public String computeHash(
            String prevHash,
            String eventType,
            String actorId,
            String action,
            Instant occurredAt,
            String resourceId) {

        String canonical = (prevHash == null ? "GENESIS" : prevHash)
                + "|" + eventType
                + "|" + actorId
                + "|" + action
                + "|" + occurredAt.toString()
                + "|" + (resourceId == null ? "" : resourceId);

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(canonical.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }
}
