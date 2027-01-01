package net.plat12.essenceofminecraft.util.payload.servertoclient;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.particle.particles.boid.firefly.ClientFireflySwarms;
import net.plat12.essenceofminecraft.util.misc.FireflySwarm;

import static net.plat12.essenceofminecraft.util.ModUtils.handlePacket;

public record FireflySwarmPacket(FireflySwarm swarm) implements CustomPacketPayload {
    public static final Type<FireflySwarmPacket> TYPE = new Type<>(EssenceOfMinecraft.modIdentifier("firefly_swarm_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, FireflySwarmPacket> STREAM_CODEC = StreamCodec.composite(
            FireflySwarm.STREAM_CODEC,
            FireflySwarmPacket::swarm,
            FireflySwarmPacket::new
    );

    public static void handle(FireflySwarmPacket packet, IPayloadContext context) {
        handlePacket(context, () -> ClientFireflySwarms.addSwarm(packet.swarm));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
