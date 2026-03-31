package com.aivillagers.aivillagers.util;

/**
 * Tracks whether enough time has elapsed since the last AI request for a
 * single NPC.
 *
 * <p>Uses wall-clock time ({@link System#currentTimeMillis()}) so that
 * cooldowns are unaffected by game tick rate fluctuations.</p>
 */
public class CooldownHelper {

    private final long cooldownMs;
    private long lastTriggerMs;

    /**
     * @param cooldownMs minimum milliseconds between triggers
     */
    public CooldownHelper(long cooldownMs) {
        this.cooldownMs = cooldownMs;
        // Start with last trigger far in the past so the first call is
        // always ready.
        this.lastTriggerMs = 0L;
    }

    /**
     * Returns {@code true} when the cooldown period has elapsed and the
     * next trigger is allowed.
     */
    public boolean isReady() {
        return (System.currentTimeMillis() - lastTriggerMs) >= cooldownMs;
    }

    /**
     * Records the current time as the last trigger moment, restarting
     * the cooldown.
     */
    public void reset() {
        lastTriggerMs = System.currentTimeMillis();
    }

    /**
     * Returns the configured cooldown duration in milliseconds.
     */
    public long getCooldownMs() {
        return cooldownMs;
    }

    /**
     * Returns the remaining milliseconds before the next trigger is
     * allowed, or {@code 0} if the cooldown has already elapsed.
     */
    public long getRemainingMs() {
        long elapsed = System.currentTimeMillis() - lastTriggerMs;
        return Math.max(0L, cooldownMs - elapsed);
    }
}
