package com.aivillagers.aivillagers.behavior;

import java.util.Map;

/**
 * Maps action strings returned by the AI (and fallback keys) to typed
 * {@link MoveGoal} values that the {@link MovementExecutor} understands.
 *
 * <p>Unknown action strings fall back to {@link MoveGoal#IDLE} so that
 * unrecognised AI output never throws an exception.</p>
 */
public class GoalMapper {

    private static final Map<String, MoveGoal> ACTION_MAP = Map.ofEntries(
            Map.entry("idle",               MoveGoal.IDLE),
            Map.entry("go_to_work",         MoveGoal.GO_TO_WORK),
            Map.entry("go_to_workstation",  MoveGoal.GO_TO_WORK),
            Map.entry("go_to_centre",       MoveGoal.GO_TO_VILLAGE_CENTRE),
            Map.entry("go_to_village",      MoveGoal.GO_TO_VILLAGE_CENTRE),
            Map.entry("go_to_gate",         MoveGoal.GO_TO_GATE),
            Map.entry("go_home",            MoveGoal.GO_HOME),
            Map.entry("go_to_bed",          MoveGoal.GO_HOME),
            Map.entry("approach_player",    MoveGoal.APPROACH_PLAYER),
            Map.entry("move_to_player",     MoveGoal.APPROACH_PLAYER),
            Map.entry("retreat",            MoveGoal.RETREAT_FROM_PLAYER),
            Map.entry("retreat_from_player",MoveGoal.RETREAT_FROM_PLAYER),
            Map.entry("flee_threat",        MoveGoal.FLEE_THREAT),
            Map.entry("run_away",           MoveGoal.FLEE_THREAT),
            Map.entry("follow_guard",       MoveGoal.FOLLOW_GUARD),
            Map.entry("wander",             MoveGoal.WANDER),
            Map.entry("patrol",             MoveGoal.WANDER),
            Map.entry("observe",            MoveGoal.OBSERVE),
            Map.entry("look_around",        MoveGoal.OBSERVE)
    );

    private static final Map<String, MoveGoal> FALLBACK_MAP = Map.of(
            "flee_threat",    MoveGoal.FLEE_THREAT,
            "go_home",        MoveGoal.GO_HOME,
            "resume_routine", MoveGoal.GO_TO_WORK,
            "idle",           MoveGoal.IDLE
    );

    /**
     * Converts an AI action string to a {@link MoveGoal}.
     *
     * @param action the action field from the AI response
     * @return the corresponding goal, or {@link MoveGoal#IDLE} if unknown
     */
    public MoveGoal map(String action) {
        if (action == null) return MoveGoal.IDLE;
        return ACTION_MAP.getOrDefault(action.toLowerCase().trim(), MoveGoal.IDLE);
    }

    /**
     * Converts a fallback key to a {@link MoveGoal}.
     *
     * @param fallbackKey the key used in {@link BehaviorPlanner#planFallback}
     * @return the corresponding goal, or {@link MoveGoal#IDLE} if unknown
     */
    public MoveGoal mapFallback(String fallbackKey) {
        if (fallbackKey == null) return MoveGoal.IDLE;
        return FALLBACK_MAP.getOrDefault(fallbackKey.toLowerCase().trim(), MoveGoal.IDLE);
    }
}
