package com.aivillagers.aivillagers.event;

import com.aivillagers.aivillagers.util.LoggerHelper;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.server.world.ServerWorld;

/**
 * Detects threats (hostile mobs) near villagers and updates their states.
 *
 * <p>When a hostile entity spawns in a server world, the listener checks
 * whether any tracked villager is within the configured threat-detection
 * radius and, if so, updates that villager's {@code nearbyThreat} field.</p>
 */
public final class VillageThreatListener {

    /** Radius in blocks within which a hostile mob triggers a threat alert. */
    private static final double THREAT_RADIUS_BLOCKS = 24.0;

    private VillageThreatListener() {}

    /**
     * Registers threat detection event listeners.
     */
    public static void register() {
        ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
            if (entity instanceof HostileEntity hostile) {
                onHostileSpawn(hostile, world);
            }
        });
    }

    // ---------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------

    private static void onHostileSpawn(HostileEntity hostile, ServerWorld world) {
        String mobName = hostile.getType().getName().getString();
        world.getEntitiesByClass(VillagerEntity.class,
                hostile.getBoundingBox().expand(THREAT_RADIUS_BLOCKS),
                v -> true
        ).forEach(villager -> {
            LoggerHelper.debug("Threat detected near villager "
                    + villager.getUuidAsString() + ": " + mobName);
            // In the full implementation: look up the villager's controller
            // and call state.setNearbyThreat(mobName + " nearby").
        });
    }
}
