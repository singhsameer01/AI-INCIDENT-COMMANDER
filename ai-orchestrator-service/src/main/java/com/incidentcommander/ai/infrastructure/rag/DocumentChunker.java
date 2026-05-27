package com.incidentcommander.ai.infrastructure.rag;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Splits long documents into overlapping text chunks suitable for embedding and
 * storage in the vector store.
 *
 * <p>Default chunk size is 512 characters with a 50-character overlap to preserve
 * context at chunk boundaries.</p>
 */
@Component
public class DocumentChunker {

    private static final int DEFAULT_CHUNK_SIZE = 512;
    private static final int DEFAULT_OVERLAP = 50;

    /**
     * Splits {@code content} into overlapping chunks.
     *
     * @param content   the document text to split
     * @param chunkSize maximum characters per chunk
     * @param overlap   number of characters to repeat at the start of the next chunk
     * @return ordered list of text chunks; never {@code null}
     */
    public List<String> chunk(String content, int chunkSize, int overlap) {
        if (content == null || content.isBlank()) {
            return List.of();
        }

        int effectiveChunkSize = chunkSize > 0 ? chunkSize : DEFAULT_CHUNK_SIZE;
        int effectiveOverlap = Math.max(0, Math.min(overlap, effectiveChunkSize - 1));

        List<String> chunks = new ArrayList<>();
        int start = 0;
        int length = content.length();

        while (start < length) {
            int end = Math.min(start + effectiveChunkSize, length);
            chunks.add(content.substring(start, end));
            // Advance by (chunkSize - overlap) to create the sliding window
            start += effectiveChunkSize - effectiveOverlap;
            if (effectiveOverlap == 0) {
                // No overlap: just advance by chunkSize to avoid infinite loop
                start = end;
            }
        }

        return List.copyOf(chunks);
    }

    /**
     * Convenience overload using default chunk size (512) and overlap (50).
     */
    public List<String> chunk(String content) {
        return chunk(content, DEFAULT_CHUNK_SIZE, DEFAULT_OVERLAP);
    }
}
