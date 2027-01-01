package net.plat12.essenceofminecraft.util.payload.servertoclient;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.util.ModUtils;
import net.plat12.essenceofminecraft.util.payload.ClientStorage;

import java.util.ArrayList;
import java.util.List;

public record EnchantmentDiscoveryPacket(
        List<ResourceKey<Enchantment>> enchantments) implements CustomPacketPayload {
    public static final Type<EnchantmentDiscoveryPacket> TYPE = new Type<>(EssenceOfMinecraft.modIdentifier("enchantment_discovery_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, EnchantmentDiscoveryPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.collection(ArrayList::new, ResourceKey.streamCodec(Registries.ENCHANTMENT)),
            EnchantmentDiscoveryPacket::enchantments,
            EnchantmentDiscoveryPacket::new
    );

    public static void handle(EnchantmentDiscoveryPacket packet, IPayloadContext context) {
        ModUtils.handlePacket(context, () -> ClientStorage.discoverEnchantments(packet.enchantments()));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

}
