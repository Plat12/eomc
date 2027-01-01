package net.plat12.essenceofminecraft.util.payload.servertoclient;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.util.ModUtils;
import net.plat12.essenceofminecraft.util.payload.ClientStorage;

public record SeedPacket(long seed) implements CustomPacketPayload {
    public static final Type<SeedPacket> TYPE = new Type<>(EssenceOfMinecraft.modIdentifier("seed_packet"));

    public static final StreamCodec<ByteBuf, SeedPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.LONG,
            SeedPacket::seed,
            SeedPacket::new
    );

    public static void handle(SeedPacket packet, IPayloadContext context) {
        ModUtils.handlePacket(context, () -> ClientStorage.setSeed(packet.seed()));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
