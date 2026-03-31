package com.aivillagers.aivillagers.entity;

/**
 * Represents the fixed personality profile of an NPC.
 *
 * <p>Each trait is an integer in the range {@code [0, 100]}, where
 * {@code 0} means the trait is completely absent and {@code 100} means
 * it dominates the NPC's behaviour.  Reasonable mid-point defaults are
 * provided so that newly created villagers behave sensibly out of the
 * box.</p>
 */
public class VillagerPersonality {

    /** How eager the NPC is to initiate conversations and socialise. */
    private int extroversion = 50;

    /** How carefully the NPC weighs risks before acting. */
    private int caution = 50;

    /** How willing the NPC is to help others without reward. */
    private int kindness = 60;

    /** How drawn the NPC is to new places, items and conversations. */
    private int curiosity = 50;

    /** How reliable and work-focused the NPC is. */
    private int discipline = 60;

    /** How strongly the NPC prioritises profit or resources. */
    private int greed = 30;

    /** Willingness to confront threats or defend others. */
    private int courage = 50;

    // ---------------------------------------------------------------
    // Factory helpers
    // ---------------------------------------------------------------

    /** Returns a personality preset that is outgoing and warm. */
    public static VillagerPersonality friendly() {
        VillagerPersonality p = new VillagerPersonality();
        p.extroversion = 80;
        p.kindness = 85;
        p.curiosity = 60;
        p.caution = 30;
        return p;
    }

    /** Returns a cantankerous, suspicious personality. */
    public static VillagerPersonality grumpy() {
        VillagerPersonality p = new VillagerPersonality();
        p.extroversion = 20;
        p.kindness = 20;
        p.caution = 75;
        p.greed = 60;
        return p;
    }

    /** Returns a timid, risk-averse personality. */
    public static VillagerPersonality fearful() {
        VillagerPersonality p = new VillagerPersonality();
        p.caution = 95;
        p.courage = 10;
        p.extroversion = 25;
        return p;
    }

    /** Returns a bold, protective personality. */
    public static VillagerPersonality protective() {
        VillagerPersonality p = new VillagerPersonality();
        p.courage = 90;
        p.kindness = 75;
        p.caution = 40;
        p.greed = 10;
        return p;
    }

    // ---------------------------------------------------------------
    // Accessors
    // ---------------------------------------------------------------

    public int getExtroversion() { return extroversion; }
    public void setExtroversion(int v) { extroversion = clamp(v); }

    public int getCaution() { return caution; }
    public void setCaution(int v) { caution = clamp(v); }

    public int getKindness() { return kindness; }
    public void setKindness(int v) { kindness = clamp(v); }

    public int getCuriosity() { return curiosity; }
    public void setCuriosity(int v) { curiosity = clamp(v); }

    public int getDiscipline() { return discipline; }
    public void setDiscipline(int v) { discipline = clamp(v); }

    public int getGreed() { return greed; }
    public void setGreed(int v) { greed = clamp(v); }

    public int getCourage() { return courage; }
    public void setCourage(int v) { courage = clamp(v); }

    // ---------------------------------------------------------------
    // Derived helpers used by PromptBuilder / BehaviorPlanner
    // ---------------------------------------------------------------

    /** {@code true} when the NPC is likely to start a conversation. */
    public boolean isTalkative() {
        return extroversion >= 60;
    }

    /** {@code true} when the NPC prefers to flee rather than stand ground. */
    public boolean prefersFleeingDanger() {
        return courage < 40 || caution > 70;
    }

    private static int clamp(int v) {
        return Math.max(0, Math.min(100, v));
    }

    @Override
    public String toString() {
        return String.format(
                "Personality{extroversion=%d, caution=%d, kindness=%d, " +
                "curiosity=%d, discipline=%d, greed=%d, courage=%d}",
                extroversion, caution, kindness, curiosity, discipline, greed, courage);
    }
}
