package net.plat12.essenceofminecraft.util.payload.servertoclient;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.entity.client.luminary.FlyingAllay;

import static net.plat12.essenceofminecraft.util.ModUtils.handlePacket;

public record LuminaryFlightPacket(Vec3 origin, Vec3 target,
                                   ItemStack stack, long departureTick, long travelTicks) implements CustomPacketPayload {
    public static final Type<LuminaryFlightPacket> TYPE = new Type<>(EssenceOfMinecraft.modIdentifier("luminary_flight_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, LuminaryFlightPacket> STREAM_CODEC =
            StreamCodec.composite(
                    Vec3.STREAM_CODEC, LuminaryFlightPacket::origin,
                    Vec3.STREAM_CODEC, LuminaryFlightPacket::target,
                    ItemStack.OPTIONAL_STREAM_CODEC, LuminaryFlightPacket::stack,
                    ByteBufCodecs.LONG, LuminaryFlightPacket::departureTick,
                    ByteBufCodecs.VAR_LONG, LuminaryFlightPacket::travelTicks,
                    LuminaryFlightPacket::new
            );

    public static void handle(LuminaryFlightPacket packet, IPayloadContext context) {
        handlePacket(context, () -> {
            if (context.player().level() instanceof ClientLevel level) {
                FlyingAllay.addFlight(level, packet.origin, packet.target,
                        packet.stack, packet.departureTick, packet.travelTicks);
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
