package com.aivillagers.aivillagers.network;

import com.aivillagers.aivillagers.AIVillagersMod;
import com.aivillagers.aivillagers.util.LoggerHelper;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.util.Identifier;

/**
 * Registers all custom network packets for the AI Villagers mod.
 *
 * <p>Called once from {@link com.aivillagers.aivillagers.AIVillagersMod#onInitialize()}.</p>
 */
public final class PacketRegistry {

    private PacketRegistry() {}

    /**
     * Registers server-to-client payload types.
     *
     * <p>Must be called on both sides before any packet is sent or
     * received.</p>
     */
    public static void register() {
        LoggerHelper.debug("Registering AI Villagers network packets…");

        // Server → Client: villager state sync
        PayloadTypeRegistry.playS2C().register(
                VillagerSyncPacket.ID,
                VillagerSyncPacket.CODEC
        );

        // Server → Client: dialogue message
        PayloadTypeRegistry.playS2C().register(
                DialoguePacket.ID,
                DialoguePacket.CODEC
        );

        LoggerHelper.debug("Network packets registered.");
    }

    /**
     * Convenience factory for {@link Identifier} values within this mod's
     * namespace.
     */
    public static Identifier id(String path) {
        return Identifier.of(AIVillagersMod.MOD_ID, path);
    }
}
