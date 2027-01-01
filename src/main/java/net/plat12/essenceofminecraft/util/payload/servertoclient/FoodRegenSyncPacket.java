package net.plat12.essenceofminecraft.util.payload.servertoclient;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.data.attachment.attachments.FoodRegenHandler;
import net.plat12.essenceofminecraft.util.ClientUtils;
import net.plat12.essenceofminecraft.util.ModUtils;

public record FoodRegenSyncPacket(FoodRegenHandler handler) implements CustomPacketPayload {
    public static final Type<FoodRegenSyncPacket> TYPE = new Type<>(EssenceOfMinecraft.modIdentifier("food_regen_sync_packet"));

    public static final StreamCodec<ByteBuf, FoodRegenSyncPacket> STREAM_CODEC = StreamCodec.composite(
            FoodRegenHandler.STREAM_CODEC,
            FoodRegenSyncPacket::handler,
            FoodRegenSyncPacket::new
    );

    public static void handle(FoodRegenSyncPacket packet, IPayloadContext context) {
        ModUtils.handlePacket(context, () -> {
            LocalPlayer player = (LocalPlayer) context.player();
            ((ModUtils.FoodRegenHandlerHolder) player.getFoodData()).eomc$setHandler(packet.handler);
            ClientUtils.showXpBar(player);
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
