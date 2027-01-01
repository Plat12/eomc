package net.plat12.essenceofminecraft.data.attachment.attachments;

import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.objects.Object2IntArrayMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import net.plat12.essenceofminecraft.data.attachment.ModDataAttachments;
import net.plat12.essenceofminecraft.enchantment.EnchantmentUtils;
import net.plat12.essenceofminecraft.util.ModUtils;

import java.util.HashMap;
import java.util.Map;

public record PersistedItems(Map<Integer, ItemStack> items) {
    public static final Object2IntArrayMap<EquipmentSlot> EQUIPMENT_SLOT_TO_SLOT = createSlotToEquipmentSlot();

    public static final Codec<PersistedItems> CODEC = ModUtils.mapCodec(Codec.INT, ItemStack.CODEC)
            .xmap(PersistedItems::new, PersistedItems::items);

    public static final StreamCodec<RegistryFriendlyByteBuf, PersistedItems> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.map(HashMap::new, ByteBufCodecs.VAR_INT, ItemStack.OPTIONAL_STREAM_CODEC),
            PersistedItems::items,
            PersistedItems::new
    );

    private static Object2IntArrayMap<EquipmentSlot> createSlotToEquipmentSlot() {
        Object2IntArrayMap<EquipmentSlot> result = new Object2IntArrayMap<>(Inventory.EQUIPMENT_SLOT_MAPPING.size());
        result.defaultReturnValue(-1);
        Inventory.EQUIPMENT_SLOT_MAPPING.forEach((slot, equipSlot) -> result.put(equipSlot, slot));
        return result;
    }

    public static PersistedItems empty() {
        return new PersistedItems(new HashMap<>());
    }


    public static void createAndStore(Player player) {
        if (!(player.level() instanceof ServerLevel level)
                || level.getGameRules().get(GameRules.KEEP_INVENTORY)) return;
        Inventory inventory = player.getInventory();
        Map<Integer, ItemStack> items = new HashMap<>();
        for (EquipmentSlot equipSlot : EquipmentSlot.values()) {
            if (equipSlot == EquipmentSlot.MAINHAND) continue;
            int slot = EQUIPMENT_SLOT_TO_SLOT.getInt(equipSlot);
            if (slot < Inventory.INVENTORY_SIZE) continue;
            ItemStack item = inventory.getItem(slot);
            if (EnchantmentUtils.persistsOnDeath(item)) {
                items.put(slot, item.copy());
            }
        }

        for (int slot = 0; slot < Inventory.INVENTORY_SIZE; slot++) {
            ItemStack item = inventory.getItem(slot);
            if (EnchantmentUtils.persistsOnDeath(item)) {
                items.put(slot, item.copy());
            }
        }
        if (items.isEmpty()) return;
        player.setData(ModDataAttachments.PERSISTED_ITEMS, new PersistedItems(items));
    }

    public static void applyAndRemove(Player player) {
        Map<Integer, ItemStack> items = player.getData(ModDataAttachments.PERSISTED_ITEMS).items;
        if (items.isEmpty()) {
            player.removeData(ModDataAttachments.PERSISTED_ITEMS);
            return;
        }
        Inventory inventory = player.getInventory();
        items.forEach(inventory::setItem);
        player.removeData(ModDataAttachments.PERSISTED_ITEMS);
    }


}
