package net.plat12.essenceofminecraft.util.payload.servertoclient;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.particle.particles.boid.firefly.ClientFireflySwarms;

import static net.plat12.essenceofminecraft.util.ModUtils.handlePacket;

public record FireflySwarmRemovalPacket(int id) implements CustomPacketPayload {
    public static final Type<FireflySwarmRemovalPacket> TYPE = new Type<>(EssenceOfMinecraft.modIdentifier("firefly_swarm_removal_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, FireflySwarmRemovalPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            FireflySwarmRemovalPacket::id,
            FireflySwarmRemovalPacket::new
    );

    public static void handle(FireflySwarmRemovalPacket packet, IPayloadContext context) {
        handlePacket(context, () -> ClientFireflySwarms.dismissSwarm(packet.id));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
