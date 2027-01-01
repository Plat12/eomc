package net.plat12.essenceofminecraft.util.payload.servertoclient;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;

import static net.plat12.essenceofminecraft.util.ModUtils.handlePacket;

public record SkyFlashPacket(int ticks) implements CustomPacketPayload {
    public static final Type<SkyFlashPacket> TYPE = new Type<>(EssenceOfMinecraft.modIdentifier("sky_flash_packet"));

    public static final StreamCodec<ByteBuf, SkyFlashPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            SkyFlashPacket::ticks,
            SkyFlashPacket::new
    );

    public static void handle(SkyFlashPacket packet, IPayloadContext context) {
        handlePacket(context, () -> context.player().level().setSkyFlashTime(packet.ticks()));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
