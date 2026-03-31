package com.aivillagers.aivillagers.entity;

import com.aivillagers.aivillagers.ai.AIGatewayClient;
import com.aivillagers.aivillagers.ai.AIResponse;
import com.aivillagers.aivillagers.ai.PromptBuilder;
import com.aivillagers.aivillagers.ai.SafetyValidator;
import com.aivillagers.aivillagers.behavior.BehaviorPlanner;
import com.aivillagers.aivillagers.persistence.MemoryRepository;
import com.aivillagers.aivillagers.persistence.PersonalityRepository;
import com.aivillagers.aivillagers.util.CooldownHelper;
import com.aivillagers.aivillagers.util.LoggerHelper;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Central controller for an AI-driven villager.
 *
 * <p>Ties together {@link VillagerState}, the {@link AIGatewayClient} and
 * the {@link BehaviorPlanner}.  One controller instance is created per
 * tracked villager and lives until that entity unloads.</p>
 *
 * <p>All AI calls are made asynchronously so they never block the main
 * server thread.</p>
 */
public class AIVillagerController {

    /** Minimum time in milliseconds between AI requests for this NPC. */
    private static final long AI_COOLDOWN_MS = 15_000L;

    private final VillagerState state;
    private final AIGatewayClient gatewayClient;
    private final BehaviorPlanner behaviorPlanner;
    private final CooldownHelper cooldown;

    public AIVillagerController(VillagerState state,
                                AIGatewayClient gatewayClient,
                                BehaviorPlanner behaviorPlanner) {
        this.state = state;
        this.gatewayClient = gatewayClient;
        this.behaviorPlanner = behaviorPlanner;
        this.cooldown = new CooldownHelper(AI_COOLDOWN_MS);
    }

    // ---------------------------------------------------------------
    // Public API
    // ---------------------------------------------------------------

    /**
     * Called on each decision tick (typically every few seconds).
     * If the NPC is off cooldown a new AI cycle is triggered
     * asynchronously.
     */
    public void tick() {
        if (!cooldown.isReady()) {
            return;
        }
        cooldown.reset();
        triggerAICycleAsync();
    }

    /**
     * Forces an immediate AI interaction cycle regardless of cooldown.
     * Use this when a player directly interacts with the villager.
     */
    public void triggerImmediateInteraction(String playerName) {
        state.setNearbyPlayerName(playerName);
        cooldown.reset();
        triggerAICycleAsync();
    }

    public VillagerState getState() {
        return state;
    }

    // ---------------------------------------------------------------
    // Internal helpers
    // ---------------------------------------------------------------

    private void triggerAICycleAsync() {
        String prompt = PromptBuilder.build(state);

        CompletableFuture
                .supplyAsync(() -> gatewayClient.sendPrompt(prompt))
                .thenAccept(response -> {
                    if (response == null) {
                        applyFallback();
                        return;
                    }
                    if (!SafetyValidator.validate(response)) {
                        LoggerHelper.warn("Unsafe AI response for villager "
                                + state.getName() + " – applying fallback.");
                        applyFallback();
                        return;
                    }
                    applyResponse(response);
                })
                .exceptionally(ex -> {
                    LoggerHelper.error("AI cycle failed for " + state.getName(), ex);
                    applyFallback();
                    return null;
                });
    }

    private void applyResponse(AIResponse response) {
        state.setEmotion(response.getEmotion());
        state.getMemory().remember(response.getSpeech());
        behaviorPlanner.plan(state, response);

        // Persist updated memory after each AI cycle
        MemoryRepository.save(state.getVillagerUuid(), state.getMemory());
    }

    /** Applies safe, rule-based behaviour when the AI is unavailable. */
    private void applyFallback() {
        if (state.hasThreat()) {
            state.setEmotion(VillagerEmotion.SCARED);
            behaviorPlanner.planFallback(state, "flee_threat");
        } else if (state.isNight()) {
            state.setEmotion(VillagerEmotion.SLEEPY);
            behaviorPlanner.planFallback(state, "go_home");
        } else {
            state.setEmotion(VillagerEmotion.NEUTRAL);
            behaviorPlanner.planFallback(state, "resume_routine");
        }
    }
}
