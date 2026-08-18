package net.messer.remote_controlled.network;

import net.messer.remote_controlled.RemoteControlled;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Client -> server: cycle the held remote's active binding channel by direction (+1/-1). */
public record CycleChannelPayload(int direction) implements CustomPayload {

    public static final CustomPayload.Id<CycleChannelPayload> ID =
            new CustomPayload.Id<>(Identifier.of(RemoteControlled.MOD_ID, "cycle_channel"));

    public static final PacketCodec<RegistryByteBuf, CycleChannelPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.VAR_INT, CycleChannelPayload::direction, CycleChannelPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
