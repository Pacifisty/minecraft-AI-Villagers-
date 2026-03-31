package com.aivillagers.aivillagers.entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Short-term episodic memory for an NPC.
 *
 * <p>Stores up to {@value #MAX_ENTRIES} recent textual observations.
 * Oldest entries are evicted automatically when the capacity is exceeded.
 * This class is <em>not</em> thread-safe – callers must synchronise externally
 * if accessed from multiple threads.</p>
 */
public class VillagerMemory {

    /** Maximum number of memory entries kept in the short-term buffer. */
    public static final int MAX_ENTRIES = 50;

    private final List<String> entries = new ArrayList<>();

    /**
     * Records a new memory entry.
     *
     * @param event a short, human-readable description of what happened
     */
    public void remember(String event) {
        if (event == null || event.isBlank()) {
            return;
        }
        if (entries.size() >= MAX_ENTRIES) {
            entries.remove(0);
        }
        entries.add(event);
    }

    /**
     * Returns an unmodifiable view of all current memory entries, from
     * oldest to newest.
     */
    public List<String> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    /**
     * Returns the {@code n} most recent entries (or all entries if fewer
     * than {@code n} exist).
     *
     * @param n the maximum number of entries to return
     */
    public List<String> getRecent(int n) {
        if (n <= 0) {
            return Collections.emptyList();
        }
        int from = Math.max(0, entries.size() - n);
        return Collections.unmodifiableList(entries.subList(from, entries.size()));
    }

    /** Removes all stored entries. */
    public void clear() {
        entries.clear();
    }

    /** Returns the number of entries currently held. */
    public int size() {
        return entries.size();
    }
}
