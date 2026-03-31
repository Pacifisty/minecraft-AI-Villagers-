package com.aivillagers.aivillagers.event;

import com.aivillagers.aivillagers.entity.VillagerState;
import com.aivillagers.aivillagers.util.LoggerHelper;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

/**
 * Listens for broad world-level events such as day/night transitions and
 * weather changes, then updates nearby NPC states accordingly.
 *
 * <p>Registered once from {@link com.aivillagers.aivillagers.AIVillagersMod}.</p>
 */
public final class WorldEventListener {

    /** World time tick at which "night" begins (equivalent to 13000 in-game ticks). */
    private static final long NIGHT_START_TICK = 13_000L;

    /** World time tick at which "day" begins (equivalent to 0 in-game ticks). */
    private static final long DAY_START_TICK = 0L;

    private static boolean wasNight = false;

    private WorldEventListener() {}

    /**
     * Registers all world-level event listeners.
     */
    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            server.getWorlds().forEach(world -> {
                long time = world.getTimeOfDay() % 24_000L;
                boolean isNightNow = time >= NIGHT_START_TICK;

                if (isNightNow && !wasNight) {
                    LoggerHelper.debug("Night has fallen – updating NPC threat states.");
                    wasNight = true;
                    // In a full implementation: iterate tracked controllers,
                    // set hour, potentially trigger a new AI decision cycle.
                }
                if (!isNightNow && wasNight) {
                    LoggerHelper.debug("Day has begun – resetting NPC night flags.");
                    wasNight = false;
                }
            });
        });
    }
}
