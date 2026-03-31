package com.aivillagers.aivillagers.ai;

import com.aivillagers.aivillagers.entity.VillagerEmotion;
import com.aivillagers.aivillagers.util.LoggerHelper;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

/**
 * Converts a raw JSON string returned by the AI gateway into a typed
 * {@link AIResponse} object.
 *
 * <p>The parser is intentionally lenient: missing or unrecognised fields
 * fall back to sensible defaults rather than throwing exceptions, so that
 * partial responses are still usable.</p>
 */
public final class AIResponseParser {

    private AIResponseParser() {}

    /**
     * Parses {@code json} into an {@link AIResponse}.
     *
     * @param json the raw JSON string from the AI gateway
     * @return a populated {@link AIResponse}, or {@code null} if the JSON
     *         is completely invalid
     */
    public static AIResponse parse(String json) {
        if (json == null || json.isBlank()) {
            LoggerHelper.warn("AIResponseParser received empty response.");
            return null;
        }

        try {
            JsonObject obj = JsonParser.parseString(json).getAsJsonObject();

            String intent  = getString(obj, "intent",  "idle");
            String speech  = getString(obj, "speech",  "");
            String action  = getString(obj, "action",  "idle");
            String emotStr = getString(obj, "emotion", "neutral");

            VillagerEmotion emotion = parseEmotion(emotStr);

            return new AIResponse(intent, speech, emotion, action);

        } catch (JsonSyntaxException | IllegalStateException e) {
            LoggerHelper.error("Failed to parse AI response: " + json, e);
            return null;
        }
    }

    // ---------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------

    private static String getString(JsonObject obj, String key, String defaultValue) {
        if (obj.has(key) && !obj.get(key).isJsonNull()) {
            return obj.get(key).getAsString().trim();
        }
        return defaultValue;
    }

    private static VillagerEmotion parseEmotion(String raw) {
        // Map common AI-generated labels to our enum values
        return switch (raw.toLowerCase()) {
            case "happy", "joyful", "pleased"    -> VillagerEmotion.HAPPY;
            case "scared", "afraid", "terrified" -> VillagerEmotion.SCARED;
            case "angry", "furious", "annoyed"   -> VillagerEmotion.ANGRY;
            case "worried", "concerned", "anxious" -> VillagerEmotion.WORRIED;
            case "curious", "interested"         -> VillagerEmotion.CURIOUS;
            case "generous", "grateful"          -> VillagerEmotion.GENEROUS;
            case "sleepy", "tired"               -> VillagerEmotion.SLEEPY;
            case "focused", "determined"         -> VillagerEmotion.FOCUSED;
            default                              -> VillagerEmotion.NEUTRAL;
        };
    }
}
