package net.plat12.essenceofminecraft.util.payload.clienttoserver;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.gui.menu.CustomAnvilMenu;

import java.util.Optional;

import static net.plat12.essenceofminecraft.util.ModUtils.handlePacket;

public record PerfectableEnchantUpdatePacket(Optional<Holder<Enchantment>> enchantment) implements CustomPacketPayload {
    public static final Type<PerfectableEnchantUpdatePacket> TYPE = new Type<>(EssenceOfMinecraft.modIdentifier("perfectable_enchant_update_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PerfectableEnchantUpdatePacket> STREAM_CODEC =
            ByteBufCodecs.optional(Enchantment.STREAM_CODEC)
                    .map(PerfectableEnchantUpdatePacket::new, PerfectableEnchantUpdatePacket::enchantment);

    public static void handle(PerfectableEnchantUpdatePacket packet, IPayloadContext context) {
        handlePacket(context, () -> {
            if (context.player() instanceof ServerPlayer player
                    && player.containerMenu instanceof CustomAnvilMenu menu) {
                menu.setPerfectSelection(packet.enchantment);
            }
        });
    }


    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
