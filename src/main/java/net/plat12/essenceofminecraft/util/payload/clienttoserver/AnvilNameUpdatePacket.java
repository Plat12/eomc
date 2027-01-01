package net.plat12.essenceofminecraft.util.payload.clienttoserver;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.gui.menu.CustomAnvilMenu;

import static net.plat12.essenceofminecraft.util.ModUtils.handlePacket;

public record AnvilNameUpdatePacket(String newName) implements CustomPacketPayload {
    public static final Type<AnvilNameUpdatePacket> TYPE = new Type<>(EssenceOfMinecraft.modIdentifier("anvil_name_update_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AnvilNameUpdatePacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            AnvilNameUpdatePacket::newName,
            AnvilNameUpdatePacket::new
    );

    public static void handle(AnvilNameUpdatePacket packet, IPayloadContext context) {
        handlePacket(context, () -> {
            if (context.player() instanceof ServerPlayer player
                    && player.containerMenu instanceof CustomAnvilMenu menu) {
                menu.setItemName(packet.newName());
            }
        });
    }


    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
