package com.aivillagers.aivillagers.ai;

import com.aivillagers.aivillagers.entity.VillagerState;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Assembles the text prompt sent to the AI gateway from an NPC's current
 * {@link VillagerState}.
 *
 * <p>The prompt follows the hybrid structure described in the project spec:
 * personality → current state → recent memory → task instruction.</p>
 */
public final class PromptBuilder {

    /** Number of recent memory entries included in every prompt. */
    private static final int RECENT_MEMORY_ENTRIES = 10;

    private PromptBuilder() {}

    /**
     * Builds a prompt string for the given {@code state}.
     *
     * @param state the NPC whose context is being serialised
     * @return a UTF-8 string ready to be sent to the AI gateway
     */
    public static String build(VillagerState state) {
        StringBuilder sb = new StringBuilder();

        sb.append("You control a Minecraft villager.\n\n");

        // Identity
        sb.append("Name: ").append(state.getName()).append("\n");
        sb.append("Profession: ").append(state.getProfession()).append("\n\n");

        // Personality
        sb.append("Personality:\n");
        appendTrait(sb, "extroversion", state.getPersonality().getExtroversion());
        appendTrait(sb, "caution",      state.getPersonality().getCaution());
        appendTrait(sb, "kindness",     state.getPersonality().getKindness());
        appendTrait(sb, "curiosity",    state.getPersonality().getCuriosity());
        appendTrait(sb, "discipline",   state.getPersonality().getDiscipline());
        appendTrait(sb, "greed",        state.getPersonality().getGreed());
        appendTrait(sb, "courage",      state.getPersonality().getCourage());
        sb.append("\n");

        // Current state
        sb.append("Current state:\n");
        sb.append("- location: ").append(state.getCurrentLocation()).append("\n");
        sb.append("- hour: ").append(formatHour(state.getCurrentHour())).append("\n");

        if (state.hasThreat()) {
            sb.append("- nearby threat: ").append(state.getNearbyThreat()).append("\n");
        }
        if (state.getNearbyPlayerName() != null) {
            String player = state.getNearbyPlayerName();
            sb.append("- nearby player: ").append(player).append("\n");
            sb.append("- reputation with player: ")
              .append(state.getReputationLabel(player)).append("\n");
        }
        sb.append("- current emotion: ").append(state.getEmotion().name().toLowerCase()).append("\n");
        sb.append("\n");

        // Recent memory
        List<String> recent = state.getMemory().getRecent(RECENT_MEMORY_ENTRIES);
        if (!recent.isEmpty()) {
            sb.append("Recent memory:\n");
            recent.forEach(entry -> sb.append("- ").append(entry).append("\n"));
            sb.append("\n");
        }

        // Instruction
        sb.append("Choose ONE intent and produce a short speech line.\n");
        sb.append("Respond ONLY with valid JSON in this exact format:\n");
        sb.append("{\"intent\": \"<intent>\", \"speech\": \"<speech>\", ");
        sb.append("\"emotion\": \"<emotion>\", \"action\": \"<action>\"}\n");

        return sb.toString();
    }

    // ---------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------

    private static void appendTrait(StringBuilder sb, String name, int value) {
        sb.append("- ").append(name).append(": ").append(value).append("\n");
    }

    private static String formatHour(int hour) {
        boolean isNight = hour >= 19 || hour < 6;
        return hour + ":00 (" + (isNight ? "night" : "day") + ")";
    }
}
