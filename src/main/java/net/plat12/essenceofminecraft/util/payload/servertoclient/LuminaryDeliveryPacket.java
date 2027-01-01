package net.plat12.essenceofminecraft.util.payload.servertoclient;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.block.entity.entities.luminary.LuminaryDelivery;
import net.plat12.essenceofminecraft.entity.client.luminary.FlyingAllay;

import static net.plat12.essenceofminecraft.util.ModUtils.handlePacket;

public record LuminaryDeliveryPacket(LuminaryDelivery delivery,
                                     long departureTick) implements CustomPacketPayload {
    public static final Type<LuminaryDeliveryPacket> TYPE = new Type<>(EssenceOfMinecraft.modIdentifier("luminary_delivery_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, LuminaryDeliveryPacket> STREAM_CODEC =
            StreamCodec.composite(
                    LuminaryDelivery.STREAM_CODEC, LuminaryDeliveryPacket::delivery,
                    ByteBufCodecs.VAR_LONG, LuminaryDeliveryPacket::departureTick,
                    LuminaryDeliveryPacket::new
            );

    public static final long REMOVAL_IDENTIFIER = -67676767L;

    public static LuminaryDeliveryPacket removePacket(LuminaryDelivery delivery) {
        return new LuminaryDeliveryPacket(delivery, REMOVAL_IDENTIFIER);
    }

    public static void handle(LuminaryDeliveryPacket packet, IPayloadContext context) {
        handlePacket(context, () -> {
            if (context.player().level() instanceof ClientLevel level) {
                long departureTick = packet.departureTick();
                if (departureTick != REMOVAL_IDENTIFIER) {
                    FlyingAllay.addDelivery(level, packet.delivery(), departureTick);
                } else {
                    FlyingAllay.removeDelivery(packet.delivery.id());
                }
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
