package net.plat12.essenceofminecraft.util.payload.clienttoserver;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;

import static net.plat12.essenceofminecraft.util.ModUtils.handlePacket;

public record HotbarCyclePacket(boolean cycleAll, boolean directionUp) implements CustomPacketPayload {
    public static final Type<HotbarCyclePacket> TYPE = new Type<>(EssenceOfMinecraft.modIdentifier("hotbar_cycle_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, HotbarCyclePacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL,
            HotbarCyclePacket::cycleAll,
            ByteBufCodecs.BOOL,
            HotbarCyclePacket::directionUp,
            HotbarCyclePacket::new
    );

    public static void handle(HotbarCyclePacket packet, IPayloadContext context) {
        handlePacket(context, () -> {
            if (context.player() instanceof ServerPlayer player) {
                cycleSlots(player, packet.cycleAll, packet.directionUp);
            }
        });
    }

    public static void cycleSlots(Player player, boolean cycleAll, boolean directionUp) {
        Inventory inventory = player.getInventory();
        if (cycleAll) {
            for (int i = 0; i < 9; i++) {
                cycleSlot(i, inventory, directionUp);
            }
        } else {
            cycleSlot(inventory.getSelectedSlot(), inventory, directionUp);
        }
    }

    private static void cycleSlot(int hotbarSlot, Inventory inventory, boolean directionUp) {
        hotbarSlot = Math.clamp(hotbarSlot, 0, 8);
        int topSlot = hotbarSlot + 9;
        int midSlot = topSlot + 9;
        int botSlot = midSlot + 9;

        ItemStack topStack = inventory.getItem(topSlot);
        ItemStack midStack = inventory.getItem(midSlot);
        ItemStack botStack = inventory.getItem(botSlot);
        ItemStack hotbarStack = inventory.getItem(hotbarSlot);

        if (directionUp) {
            inventory.setItem(hotbarSlot, topStack);
            inventory.setItem(topSlot, midStack);
            inventory.setItem(midSlot, botStack);
            inventory.setItem(botSlot, hotbarStack);
        } else {
            inventory.setItem(hotbarSlot, botStack);
            inventory.setItem(botSlot, midStack);
            inventory.setItem(midSlot, topStack);
            inventory.setItem(topSlot, hotbarStack);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}