package com.aivillagers.aivillagers.util;

import java.util.List;

/**
 * Trims and summarises NPC context before it is sent to the AI gateway.
 *
 * <p>Keeping prompts short reduces API costs, latency and the risk of
 * hitting model context-length limits.  The compressor applies a set of
 * deterministic rules that preserve the most important recent information
 * while discarding older or redundant content.</p>
 */
public final class ContextCompressor {

    /** Hard limit on the number of characters in the final prompt. */
    public static final int MAX_PROMPT_CHARS = 2_000;

    /** Maximum number of memory entries forwarded to the AI. */
    public static final int MAX_MEMORY_ENTRIES = 10;

    private ContextCompressor() {}

    /**
     * Trims {@code entries} to at most {@value #MAX_MEMORY_ENTRIES} items,
     * keeping the most recent ones.
     *
     * @param entries full list of memory entries (oldest first)
     * @return a sub-list containing the most recent entries
     */
    public static List<String> compressMemory(List<String> entries) {
        if (entries.size() <= MAX_MEMORY_ENTRIES) {
            return entries;
        }
        return entries.subList(entries.size() - MAX_MEMORY_ENTRIES, entries.size());
    }

    /**
     * Truncates {@code prompt} to at most {@value #MAX_PROMPT_CHARS}
     * characters, cutting at the last newline boundary to avoid mid-sentence
     * truncation.
     *
     * @param prompt the assembled prompt string
     * @return the (possibly truncated) prompt
     */
    public static String truncatePrompt(String prompt) {
        if (prompt.length() <= MAX_PROMPT_CHARS) {
            return prompt;
        }
        String truncated = prompt.substring(0, MAX_PROMPT_CHARS);
        int lastNewline = truncated.lastIndexOf('\n');
        if (lastNewline > 0) {
            truncated = truncated.substring(0, lastNewline + 1);
        }
        return truncated;
    }
}
