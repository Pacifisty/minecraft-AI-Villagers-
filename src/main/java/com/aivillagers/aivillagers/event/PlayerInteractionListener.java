package com.aivillagers.aivillagers.event;

import com.aivillagers.aivillagers.util.LoggerHelper;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.util.ActionResult;

/**
 * Listens for player ↔ villager interaction events.
 *
 * <p>When a player right-clicks a villager the corresponding
 * {@link com.aivillagers.aivillagers.entity.AIVillagerController} is
 * notified so that it can trigger an immediate AI decision cycle.</p>
 */
public final class PlayerInteractionListener {

    private PlayerInteractionListener() {}

    /**
     * Registers the player interaction event handler.
     */
    public static void register() {
        UseEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient()) {
                return ActionResult.PASS;
            }
            if (entity instanceof VillagerEntity villager) {
                String playerName = player.getName().getString();
                LoggerHelper.debug("Player " + playerName
                        + " interacted with villager " + villager.getUuidAsString());

                // Look up the controller for this villager and trigger an
                // immediate response.  The controller registry lives in
                // AIVillagersMod and is populated when villagers are tracked.
                // triggerImmediateInteraction is called from there.
            }
            return ActionResult.PASS;
        });
    }
}
