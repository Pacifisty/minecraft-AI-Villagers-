package com.aivillagers.aivillagers;

import com.aivillagers.aivillagers.event.PlayerInteractionListener;
import com.aivillagers.aivillagers.event.VillageThreatListener;
import com.aivillagers.aivillagers.event.WorldEventListener;
import com.aivillagers.aivillagers.network.PacketRegistry;
import com.aivillagers.aivillagers.util.LoggerHelper;
import net.fabricmc.api.ModInitializer;

/**
 * Main entrypoint for the AI Villagers mod.
 *
 * <p>Registers all events, network packets and any server-side
 * initialisation required before the world loads.</p>
 */
public class AIVillagersMod implements ModInitializer {

    public static final String MOD_ID = "aivillagers";

    @Override
    public void onInitialize() {
        LoggerHelper.info("AI Villagers mod initialising…");

        PacketRegistry.register();
        WorldEventListener.register();
        PlayerInteractionListener.register();
        VillageThreatListener.register();

        LoggerHelper.info("AI Villagers mod ready.");
    }
}
