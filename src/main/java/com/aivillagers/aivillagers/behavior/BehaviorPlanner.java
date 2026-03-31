package com.aivillagers.aivillagers.behavior;

import com.aivillagers.aivillagers.ai.AIResponse;
import com.aivillagers.aivillagers.entity.VillagerState;
import com.aivillagers.aivillagers.util.LoggerHelper;

/**
 * Translates an {@link AIResponse} into concrete in-game behaviour.
 *
 * <p>The planner acts as the bridge between the AI decision layer and the
 * Minecraft entity system.  It delegates movement to
 * {@link MovementExecutor} and social interactions to
 * {@link InteractionExecutor}.</p>
 */
public class BehaviorPlanner {

    private final GoalMapper goalMapper;
    private final MovementExecutor movementExecutor;
    private final InteractionExecutor interactionExecutor;

    public BehaviorPlanner(GoalMapper goalMapper,
                           MovementExecutor movementExecutor,
                           InteractionExecutor interactionExecutor) {
        this.goalMapper = goalMapper;
        this.movementExecutor = movementExecutor;
        this.interactionExecutor = interactionExecutor;
    }

    /**
     * Applies an AI-generated {@link AIResponse} to the NPC.
     *
     * @param state    current NPC state (may be mutated)
     * @param response validated AI response to apply
     */
    public void plan(VillagerState state, AIResponse response) {
        LoggerHelper.debug(state.getName() + " → intent=" + response.getIntent()
                + ", action=" + response.getAction());

        // Broadcast speech to nearby players
        if (!response.getSpeech().isBlank()) {
            interactionExecutor.speak(state, response.getSpeech());
        }

        // Resolve movement goal from the intended action
        MoveGoal goal = goalMapper.map(response.getAction());
        movementExecutor.execute(state, goal);

        // Handle social intents
        switch (response.getIntent()) {
            case "greet_player"  -> interactionExecutor.greetPlayer(state);
            case "warn_player"   -> interactionExecutor.warnPlayer(state, response.getSpeech());
            case "trade_offer"   -> interactionExecutor.offerTrade(state);
            case "call_guard"    -> interactionExecutor.callGuard(state);
            default -> { /* movement alone is sufficient */ }
        }
    }

    /**
     * Applies a rule-based fallback behaviour when the AI is unavailable.
     *
     * @param state       current NPC state
     * @param fallbackKey a simple string key identifying the fallback type
     */
    public void planFallback(VillagerState state, String fallbackKey) {
        LoggerHelper.debug(state.getName() + " applying fallback: " + fallbackKey);
        MoveGoal goal = goalMapper.mapFallback(fallbackKey);
        movementExecutor.execute(state, goal);
    }
}
