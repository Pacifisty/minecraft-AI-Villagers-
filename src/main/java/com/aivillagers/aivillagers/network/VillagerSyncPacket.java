package com.aivillagers.aivillagers.network;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.UUID;

/**
 * Server → Client packet that keeps the client's view of an NPC state in
 * sync (location label, emotion, and current speech line).
 *
 * <p>Sent whenever the NPC's observable state changes after an AI cycle.</p>
 */
public record VillagerSyncPacket(
        UUID villagerUuid,
        String name,
        String location,
        String emotionName,
        String currentSpeech
) implements CustomPayload {

    public static final CustomPayload.Id<VillagerSyncPacket> ID =
            new CustomPayload.Id<>(Identifier.of("aivillagers", "villager_sync"));

    public static final PacketCodec<PacketByteBuf, VillagerSyncPacket> CODEC =
            PacketCodec.tuple(
                    PacketCodecs.STRING, pkt -> pkt.villagerUuid().toString(),
                    PacketCodecs.STRING, VillagerSyncPacket::name,
                    PacketCodecs.STRING, VillagerSyncPacket::location,
                    PacketCodecs.STRING, VillagerSyncPacket::emotionName,
                    PacketCodecs.STRING, VillagerSyncPacket::currentSpeech,
                    (uuidStr, name, location, emotion, speech) ->
                            new VillagerSyncPacket(
                                    UUID.fromString(uuidStr),
                                    name, location, emotion, speech)
            );

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
