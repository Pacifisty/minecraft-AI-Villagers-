package com.aivillagers.aivillagers.ai;

import com.aivillagers.aivillagers.util.LoggerHelper;

import java.util.Set;

/**
 * Validates AI responses before they are applied to the game world.
 *
 * <p>The validator acts as a safety gate between the generative model and
 * the Minecraft entity system.  It rejects responses that could cause
 * inconsistent, harmful or exploitative behaviour.</p>
 */
public final class SafetyValidator {

    /** Maximum length allowed for a speech string (characters). */
    private static final int MAX_SPEECH_LENGTH = 300;

    /**
     * Intents that are explicitly blocked because they have no valid
     * in-game counterpart or could cause server issues.
     */
    private static final Set<String> BLOCKED_INTENTS = Set.of(
            "fly", "teleport", "crash_server", "delete_world",
            "give_items_hack", "op_player", "execute_command"
    );

    private SafetyValidator() {}

    /**
     * Returns {@code true} when {@code response} passes all safety checks
     * and may be applied to the game.
     *
     * @param response the response to validate
     * @return {@code true} if the response is safe
     */
    public static boolean validate(AIResponse response) {
        if (response == null) {
            return false;
        }

        // 1. Blocked intent check
        if (BLOCKED_INTENTS.contains(response.getIntent().toLowerCase())) {
            LoggerHelper.warn("SafetyValidator: blocked intent '" + response.getIntent() + "'");
            return false;
        }

        // 2. Speech length guard
        if (response.getSpeech().length() > MAX_SPEECH_LENGTH) {
            LoggerHelper.warn("SafetyValidator: speech too long ("
                    + response.getSpeech().length() + " chars)");
            return false;
        }

        // 3. Null / empty intent
        if (response.getIntent().isBlank()) {
            LoggerHelper.warn("SafetyValidator: empty intent");
            return false;
        }

        // 4. Emotion must not be null (constructor already guards this, but
        //    be defensive).
        if (response.getEmotion() == null) {
            LoggerHelper.warn("SafetyValidator: null emotion");
            return false;
        }

        return true;
    }
}
