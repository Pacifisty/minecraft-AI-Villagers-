package com.aivillagers.aivillagers.ai;

import com.aivillagers.aivillagers.entity.VillagerEmotion;

/**
 * Holds the structured output returned by the AI gateway after parsing
 * the raw JSON response.
 *
 * <p>Example AI JSON payload:
 * <pre>
 * {
 *   "intent":   "warn_player",
 *   "speech":   "Do not walk outside the village at night.",
 *   "emotion":  "concerned",
 *   "action":   "move_to_gate"
 * }
 * </pre>
 * </p>
 */
public class AIResponse {

    private final String intent;
    private final String speech;
    private final VillagerEmotion emotion;
    private final String action;

    public AIResponse(String intent, String speech, VillagerEmotion emotion, String action) {
        this.intent = intent != null ? intent : "idle";
        this.speech = speech != null ? speech : "";
        this.emotion = emotion != null ? emotion : VillagerEmotion.NEUTRAL;
        this.action = action != null ? action : "idle";
    }

    public String getIntent() { return intent; }

    public String getSpeech() { return speech; }

    public VillagerEmotion getEmotion() { return emotion; }

    public String getAction() { return action; }

    @Override
    public String toString() {
        return String.format("AIResponse{intent='%s', speech='%s', emotion=%s, action='%s'}",
                intent, speech, emotion, action);
    }
}
