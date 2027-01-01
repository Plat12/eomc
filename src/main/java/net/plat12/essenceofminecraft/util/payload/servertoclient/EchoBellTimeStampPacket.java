package net.plat12.essenceofminecraft.util.payload.servertoclient;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.util.ModUtils;

import java.util.UUID;

public record EchoBellTimeStampPacket(long timeStamp, UUID entityID) implements CustomPacketPayload {
    public static final Type<EchoBellTimeStampPacket> TYPE = new Type<>(EssenceOfMinecraft.modIdentifier("echo_bell_time_stamp_packet"));

    public static final StreamCodec<ByteBuf, EchoBellTimeStampPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.LONG,
            EchoBellTimeStampPacket::timeStamp,
            UUIDUtil.STREAM_CODEC,
            EchoBellTimeStampPacket::entityID,
            EchoBellTimeStampPacket::new
    );

    public static void handle(EchoBellTimeStampPacket packet, IPayloadContext context) {
        ModUtils.handlePacket(context, () -> {
            if (context.player().level() instanceof Level level) {
                Entity entity = level.getEntity(packet.entityID());
                if (entity != null) {
                    long ringStopTimeStamp = level.getGameTime() + packet.timeStamp();
                    entity.getPersistentData().putLong("EchoBellRingStopTimeStamp", ringStopTimeStamp);
                }
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
