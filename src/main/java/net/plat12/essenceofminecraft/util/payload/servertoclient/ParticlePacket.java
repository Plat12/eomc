package net.plat12.essenceofminecraft.util.payload.servertoclient;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.util.ModUtils;


public record ParticlePacket(ParticleOptions particleData, double x, double y, double z, double xSpeed, double ySpeed,
                             double zSpeed)
        implements CustomPacketPayload {
    public static final Type<ParticlePacket> TYPE = new Type<>(EssenceOfMinecraft.modIdentifier("particle_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ParticlePacket> STREAM_CODEC = StreamCodec.composite(
            ParticleTypes.STREAM_CODEC,
            ParticlePacket::particleData,
            ByteBufCodecs.DOUBLE,
            ParticlePacket::x,
            ByteBufCodecs.DOUBLE,
            ParticlePacket::y,
            ByteBufCodecs.DOUBLE,
            ParticlePacket::z,
            ByteBufCodecs.DOUBLE,
            ParticlePacket::xSpeed,
            ByteBufCodecs.DOUBLE,
            ParticlePacket::ySpeed,
            ByteBufCodecs.DOUBLE,
            ParticlePacket::zSpeed,
            ParticlePacket::new
    );

    public static void handle(ParticlePacket packet, IPayloadContext context) {
        ModUtils.handlePacket(context, () -> {
            if (context.player().level() instanceof Level level) {
                handle(packet, level);
            }
        });
    }

    public static void handle(ParticlePacket packet, Level level) {
        level.addParticle(packet.particleData, packet.x, packet.y, packet.z, packet.xSpeed, packet.ySpeed, packet.zSpeed);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

}
