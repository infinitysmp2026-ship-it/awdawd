package com.pixy.respect.net;

import com.pixy.respect.PixyRespectMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.Uuids;

import java.util.UUID;

/** Server -> client: "player X is now in pose Y" (pose id 0 = NONE). */
public record RespectPosePayload(UUID player, int pose) implements CustomPayload {
    public static final CustomPayload.Id<RespectPosePayload> ID =
            new CustomPayload.Id<>(Identifier.of(PixyRespectMod.MOD_ID, "pose"));

    public static final PacketCodec<RegistryByteBuf, RespectPosePayload> CODEC = PacketCodec.tuple(
            Uuids.PACKET_CODEC, RespectPosePayload::player,
            PacketCodecs.VAR_INT, RespectPosePayload::pose,
            RespectPosePayload::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
