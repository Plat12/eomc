package net.plat12.essenceofminecraft.util.payload.clienttoserver;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.gui.menu.CustomEnchantingMenu;

import static net.plat12.essenceofminecraft.util.ModUtils.handlePacket;

public record EnchantmentUpdatePacket(ResourceKey<Enchantment> enchantment, int level) implements CustomPacketPayload {
    public static final Type<EnchantmentUpdatePacket> TYPE = new Type<>(EssenceOfMinecraft.modIdentifier("enchantment_update_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, EnchantmentUpdatePacket> STREAM_CODEC = StreamCodec.composite(
            ResourceKey.streamCodec(Registries.ENCHANTMENT),
            EnchantmentUpdatePacket::enchantment,
            ByteBufCodecs.INT,
            EnchantmentUpdatePacket::level,
            EnchantmentUpdatePacket::new
    );

    public static void handle(EnchantmentUpdatePacket packet, IPayloadContext context) {
        handlePacket(context, () -> {
            if (context.player() instanceof ServerPlayer player
                    && player.containerMenu instanceof CustomEnchantingMenu menu) {
                menu.updateEnchantment(packet);
            }
        });
    }


    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
