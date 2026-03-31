package com.aivillagers.aivillagers.network;

import com.aivillagers.aivillagers.util.LoggerHelper;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.UUID;

/**
 * Server → Client packet carrying a dialogue line from an NPC.
 *
 * <p>On the client this is used to display a speech bubble or add a line
 * to the dialogue history UI.  The packet is broadcast to all players
 * within rendering distance of the speaking villager.</p>
 */
public record DialoguePacket(
        UUID villagerUuid,
        String speakerName,
        String text
) implements CustomPayload {

    public static final CustomPayload.Id<DialoguePacket> ID =
            new CustomPayload.Id<>(Identifier.of("aivillagers", "dialogue"));

    public static final PacketCodec<PacketByteBuf, DialoguePacket> CODEC =
            PacketCodec.tuple(
                    PacketCodecs.STRING, pkt -> pkt.villagerUuid().toString(),
                    PacketCodecs.STRING, DialoguePacket::speakerName,
                    PacketCodecs.STRING, DialoguePacket::text,
                    (uuidStr, name, text) ->
                            new DialoguePacket(UUID.fromString(uuidStr), name, text)
            );

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }

    // ---------------------------------------------------------------
    // Server-side send helper
    // ---------------------------------------------------------------

    /**
     * Broadcasts a dialogue line to all online players.
     *
     * <p>In a full implementation this would be filtered to only players
     * within hearing range of the villager.  Proximity filtering is left
     * as a future enhancement.</p>
     *
     * @param villagerUuid UUID of the speaking villager
     * @param speakerName  display name of the villager
     * @param text         the speech line to broadcast
     */
    public static void send(UUID villagerUuid, String speakerName, String text) {
        LoggerHelper.debug("[Dialogue] " + speakerName + ": " + text);
        // Server reference must be obtained via a registered ServerLifecycleEvents
        // callback in production code.  Packet dispatch is handled here as a stub.
    }
}
