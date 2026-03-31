package com.aivillagers.aivillagers.behavior;

import com.aivillagers.aivillagers.entity.VillagerState;
import com.aivillagers.aivillagers.network.DialoguePacket;
import com.aivillagers.aivillagers.util.LoggerHelper;

/**
 * Handles social and communicative NPC actions such as speaking,
 * greeting players, offering trades and calling guards.
 *
 * <p>Speech is broadcast through {@link DialoguePacket} so that it can
 * be rendered on the client as a dialogue bubble or chat message.</p>
 */
public class InteractionExecutor {

    /**
     * Broadcasts a speech line to players in range of {@code state}'s
     * villager.
     *
     * @param state  current NPC state
     * @param speech the text to broadcast
     */
    public void speak(VillagerState state, String speech) {
        LoggerHelper.debug(state.getName() + " says: " + speech);
        DialoguePacket.send(state.getVillagerUuid(), state.getName(), speech);
    }

    /**
     * Emits a greeting to the nearby player recorded in {@code state}.
     */
    public void greetPlayer(VillagerState state) {
        if (state.getNearbyPlayerName() == null) return;
        String greeting = buildGreeting(state);
        speak(state, greeting);
    }

    /**
     * Emits a warning directed at the nearby player.
     *
     * @param state  current NPC state
     * @param detail optional extra detail from the AI response
     */
    public void warnPlayer(VillagerState state, String detail) {
        String warning = detail.isBlank()
                ? "Be careful out there!"
                : detail;
        speak(state, warning);
    }

    /**
     * Triggers a trade-offer interaction with the nearby player.
     */
    public void offerTrade(VillagerState state) {
        LoggerHelper.debug(state.getName() + ": offering trade to "
                + state.getNearbyPlayerName());
        // In the full implementation, open the merchant UI on the server side.
    }

    /**
     * Alerts a nearby guard-type villager that help is needed.
     */
    public void callGuard(VillagerState state) {
        LoggerHelper.debug(state.getName() + ": calling for a guard");
        // In the full implementation, broadcast an event to guard NPCs.
    }

    // ---------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------

    private String buildGreeting(VillagerState state) {
        String player = state.getNearbyPlayerName();
        int rep = state.getReputation(player);
        if (rep >= 40) {
            return "Good to see you again, " + player + "!";
        } else if (rep >= 0) {
            return "Hello, " + player + ".";
        } else {
            return "What do you want?";
        }
    }
}
