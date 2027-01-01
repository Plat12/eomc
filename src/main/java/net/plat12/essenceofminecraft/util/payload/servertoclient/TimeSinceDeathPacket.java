package net.plat12.essenceofminecraft.util.payload.servertoclient;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.util.ModUtils;
import net.plat12.essenceofminecraft.util.payload.ClientStorage;

public record TimeSinceDeathPacket(int time) implements CustomPacketPayload {
    public static final Type<TimeSinceDeathPacket> TYPE = new Type<>(EssenceOfMinecraft.modIdentifier("time_since_death_packet"));

    public static final StreamCodec<ByteBuf, TimeSinceDeathPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT,
            TimeSinceDeathPacket::time,
            TimeSinceDeathPacket::new
    );

    public static void handle(TimeSinceDeathPacket packet, IPayloadContext context) {
        ModUtils.handlePacket(context, () -> ClientStorage.setTimeSinceDeath(packet.time()));

    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
