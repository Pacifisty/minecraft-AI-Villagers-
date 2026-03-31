package com.aivillagers.aivillagers.behavior;

/**
 * Represents a high-level movement goal for the NPC.
 *
 * <p>Movement goals are produced by {@link GoalMapper} and consumed by
 * {@link MovementExecutor}.  Each value maps to a specific pathfinding
 * strategy inside the game.</p>
 */
public enum MoveGoal {

    /** Stay in place – no movement required. */
    IDLE,

    /** Walk to the nearest workstation for this profession. */
    GO_TO_WORK,

    /** Move toward the village centre / meeting point. */
    GO_TO_VILLAGE_CENTRE,

    /** Walk to the gate / perimeter of the village. */
    GO_TO_GATE,

    /** Return to the NPC's assigned home block. */
    GO_HOME,

    /** Move toward the nearest player. */
    APPROACH_PLAYER,

    /** Move away from the nearest player. */
    RETREAT_FROM_PLAYER,

    /** Run away from the nearest threat at maximum speed. */
    FLEE_THREAT,

    /** Follow another villager (e.g. a guard) for safety. */
    FOLLOW_GUARD,

    /** Walk slowly around a small patrol radius. */
    WANDER,

    /** Face and watch a specific point of interest without moving. */
    OBSERVE;
}
