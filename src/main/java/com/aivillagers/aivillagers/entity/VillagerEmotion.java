package com.aivillagers.aivillagers.entity;

/**
 * Immutable value type that describes what an NPC is feeling right now.
 */
public enum VillagerEmotion {

    /** Default resting state – neither positive nor negative. */
    NEUTRAL,

    /** Positive interaction, recent good event. */
    HAPPY,

    /** Low-level unease – potential threat nearby. */
    WORRIED,

    /** Active danger – mob, night-time threat. */
    SCARED,

    /** Something bad just happened or the player behaved badly. */
    ANGRY,

    /** Altruistic, generous mood. */
    GENEROUS,

    /** Seeking new information or interactions. */
    CURIOUS,

    /** Tired – approaching or past sleep time. */
    SLEEPY,

    /** Focused on their craft or current task. */
    FOCUSED;

    /**
     * Returns {@code true} when the NPC is in a defensive/flight state
     * and should prefer keeping distance from threats.
     */
    public boolean isDefensive() {
        return this == SCARED || this == WORRIED || this == ANGRY;
    }

    /**
     * Returns {@code true} when the NPC is open to social interaction.
     */
    public boolean isSociable() {
        return this == HAPPY || this == CURIOUS || this == GENEROUS || this == NEUTRAL;
    }
}
