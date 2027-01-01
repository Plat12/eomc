package net.plat12.essenceofminecraft.util.savedata;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.plat12.essenceofminecraft.data.component.components.itemstack.SerializableItemStack;
import net.plat12.essenceofminecraft.enchantment.EnchantmentUtils;
import net.plat12.essenceofminecraft.enchantment.AnvilUtils;
import net.plat12.essenceofminecraft.util.ModUtils;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.TreeSet;

import static net.plat12.essenceofminecraft.EssenceOfMinecraft.modIdentifier;

public class LostItemsSaveData extends SavedData {
    private static final int MAX_ITEMS = 128;
    private static final Comparator<SerializableItemStack> COMPARATOR = createComparator();
    private static final SavedDataType<LostItemsSaveData> TYPE = new SavedDataType<>(
            modIdentifier("lost_items"),
            LostItemsSaveData::new,
            SerializableItemStack.CODEC.listOf().xmap(LostItemsSaveData::new, e -> e.items.stream().toList()));

    private final TreeSet<SerializableItemStack> items = new TreeSet<>(COMPARATOR);

    private LostItemsSaveData() {
    }

    private LostItemsSaveData(List<SerializableItemStack> items) {
        this.items.addAll(items);
    }

    public static LostItemsSaveData getOrCreate(ServerLevel level) {
        return ModUtils.getGlobalSavedData(TYPE, level);
    }

    private static Comparator<SerializableItemStack> createComparator() {
        return (s1, s2) -> {
            ItemStack i1 = s1.value();
            ItemStack i2 = s2.value();
            int nameComp = Boolean.compare(i2.has(DataComponents.CUSTOM_NAME), i1.has(DataComponents.CUSTOM_NAME));
            if (nameComp != 0) return nameComp;

            int rarityComp = Integer.compare(i2.getRarity().ordinal(), i1.getRarity().ordinal());
            if (rarityComp != 0) return rarityComp;

            boolean enchantable1 = i1.has(DataComponents.ENCHANTABLE);
            boolean enchantable2 = i2.has(DataComponents.ENCHANTABLE);
            int enchantableComp = Boolean.compare(enchantable2, enchantable1);
            if (enchantableComp != 0) return enchantableComp;

            if (enchantable1 && enchantable2) {

                boolean enchanted1 = EnchantmentHelper.hasAnyEnchantments(i1);
                boolean enchanted2 = EnchantmentHelper.hasAnyEnchantments(i2);
                int enchantedComp = Boolean.compare(enchanted2, enchanted1);
                if (enchantedComp != 0) return enchantedComp;

                if (enchanted1 && enchanted2) {
                    int powerComp = Double.compare(EnchantmentUtils.getBookLibraryLevels(i2), EnchantmentUtils.getBookLibraryLevels(i1));
                    if (powerComp != 0) return powerComp;
                }

                int costComp = Double.compare(AnvilUtils.getItemCost(i2), AnvilUtils.getItemCost(i1));
                if (costComp != 0) return costComp;
            }

            int damageComp = Integer.compare(i1.getDamageValue(), i2.getDamageValue());
            if (damageComp != 0) return damageComp;

            int stackSizeComp = Integer.compare(i1.getMaxStackSize(), i2.getMaxStackSize());
            if (stackSizeComp != 0) return stackSizeComp;

            int countComp = Integer.compare(i2.getCount(), i1.getCount());
            if (countComp != 0) return countComp;

            return Integer.compare(ItemStack.hashItemAndComponents(i1), ItemStack.hashItemAndComponents(i2));
        };
    }

    public void addItem(ItemStack stack) {
        if (stack.isEmpty()) return;

        for (Iterator<SerializableItemStack> it = items.iterator(); it.hasNext(); ) {
            ItemStack existing = it.next().value();

            if (ItemStack.isSameItemSameComponents(existing, stack)) {

                existing.setCount(Math.min(existing.getCount() + stack.getCount(), existing.getMaxStackSize()));
                it.remove();
                items.add(new SerializableItemStack(existing));
                setDirty();
                return;
            }
        }

        if (items.size() >= MAX_ITEMS) {
            items.pollLast();
        }

        items.add(new SerializableItemStack(stack));
        setDirty();
    }

    public SerializableItemStack getItem() {
        if (!hasItems()) return SerializableItemStack.EMPTY;
        SerializableItemStack result = items.pollFirst();
        setDirty();
        return result;
    }

    public boolean hasItems() {
        return !items.isEmpty();
    }
}
