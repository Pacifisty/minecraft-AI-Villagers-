package com.aivillagers.aivillagers.behavior;

import com.aivillagers.aivillagers.entity.VillagerState;
import com.aivillagers.aivillagers.util.LoggerHelper;

/**
 * Executes pathfinding and movement instructions for an NPC.
 *
 * <p>In a full Fabric implementation this class would obtain the
 * {@code VillagerEntity} from the server world and set its navigation
 * target or goal selector priority.  The current implementation is a
 * server-side stub that logs the intended movement so that the logic
 * can be wired to the real Minecraft API without changing the call sites.</p>
 */
public class MovementExecutor {

    /**
     * Directs the villager described by {@code state} to pursue
     * {@code goal}.
     *
     * @param state current NPC state
     * @param goal  the movement goal to pursue
     */
    public void execute(VillagerState state, MoveGoal goal) {
        LoggerHelper.debug(state.getName() + " movement goal → " + goal.name());

        switch (goal) {
            case IDLE                -> standStill(state);
            case GO_TO_WORK         -> moveToWorkstation(state);
            case GO_TO_VILLAGE_CENTRE -> moveToVillageCentre(state);
            case GO_TO_GATE         -> moveToGate(state);
            case GO_HOME            -> moveHome(state);
            case APPROACH_PLAYER    -> approachPlayer(state);
            case RETREAT_FROM_PLAYER -> retreatFromPlayer(state);
            case FLEE_THREAT        -> fleeThreat(state);
            case FOLLOW_GUARD       -> followGuard(state);
            case WANDER             -> wander(state);
            case OBSERVE            -> observe(state);
        }
    }

    // ---------------------------------------------------------------
    // Per-goal stubs – replace with real Minecraft goal API calls
    // ---------------------------------------------------------------

    private void standStill(VillagerState state) {
        // No navigation update needed
    }

    private void moveToWorkstation(VillagerState state) {
        LoggerHelper.debug(state.getName() + ": navigating to workstation");
        // navigator.moveTo(workstationPos, speed);
    }

    private void moveToVillageCentre(VillagerState state) {
        LoggerHelper.debug(state.getName() + ": navigating to village centre");
    }

    private void moveToGate(VillagerState state) {
        LoggerHelper.debug(state.getName() + ": navigating to gate");
    }

    private void moveHome(VillagerState state) {
        LoggerHelper.debug(state.getName() + ": navigating home");
    }

    private void approachPlayer(VillagerState state) {
        LoggerHelper.debug(state.getName() + ": approaching player "
                + state.getNearbyPlayerName());
    }

    private void retreatFromPlayer(VillagerState state) {
        LoggerHelper.debug(state.getName() + ": retreating from player "
                + state.getNearbyPlayerName());
    }

    private void fleeThreat(VillagerState state) {
        LoggerHelper.debug(state.getName() + ": fleeing threat: "
                + state.getNearbyThreat());
    }

    private void followGuard(VillagerState state) {
        LoggerHelper.debug(state.getName() + ": following nearest guard");
    }

    private void wander(VillagerState state) {
        LoggerHelper.debug(state.getName() + ": wandering");
    }

    private void observe(VillagerState state) {
        LoggerHelper.debug(state.getName() + ": observing surroundings");
    }
}
