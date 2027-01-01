package net.plat12.essenceofminecraft.enchantment;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import org.apache.commons.lang3.math.Fraction;


public record LibraryLevels(Object2IntOpenHashMap<Holder<Enchantment>> data) {

    public static final StreamCodec<RegistryFriendlyByteBuf, LibraryLevels> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.map(
                            Object2IntOpenHashMap::new,
                            ByteBufCodecs.holderRegistry(Registries.ENCHANTMENT),
                            ByteBufCodecs.VAR_INT
                    ),
                    LibraryLevels::data,
                    LibraryLevels::new
            );

    public static LibraryLevels create() {
        return new LibraryLevels(new Object2IntOpenHashMap<>());
    }

    public void clear() {
        data.clear();
    }


    public int addLevels(ItemStack stack) {
        return EnchantmentHelper.getEnchantmentsForCrafting(stack).entrySet().stream().mapToInt(this::addLevels).sum();
    }



    private int addLevels(Object2IntMap.Entry<Holder<Enchantment>> entry) {
        int level = entry.getIntValue();
        if (level <= 0) return 0;
        Holder<Enchantment> enchantment = entry.getKey();
        int levels = Math.min(level, enchantment.value().getMaxLevel());
        data.mergeInt(enchantment, levels, Integer::sum);
        return enchantment.is(EnchantmentTags.CURSE) ? -levels : levels;
    }

    public double getTotalLevels() {
        return Math.max(0.0D, data.object2IntEntrySet().stream()
                .mapToDouble(e -> {
                    Holder<Enchantment> holder = e.getKey();
                    return EnchantmentUtils.getLibraryLevels(e.getIntValue(), holder.value().getMaxLevel(),
                            EnchantmentUtils.getMultiplier(holder));
                }).sum());
    }


    public int getMaxLevelFor(Holder<Enchantment> enchantment) {
        return getMaxLevelFor(enchantment, enchantment.value().getMaxLevel());
    }

    public int getMaxLevelFor(Holder<Enchantment> enchantment, int max) {
        return (int) Math.floor(Math.clamp(1 +
                getLevels(enchantment, max) / ModConfig.Crafting.Enchanting.Table.LIBRARY_LEVELS_PER_EXTRA_MAX_LEVEL.get(),
                1, max));
    }

    public int getMaxEnchantmentsFor(ItemStack stack) {
        return (int) Math.floor(Math.max(1, 1 +
                getLevelsMatching(stack) / ModConfig.Crafting.Enchanting.Table.LIBRARY_LEVELS_PER_EXTRA_ENCHANTMENT.get()));
    }


    public double getLevelsMatching(ItemStack stack) {
        Fraction total = Fraction.ZERO;
        for (Object2IntMap.Entry<Holder<Enchantment>> e : data.object2IntEntrySet()) {
            Enchantment ench = e.getKey().value();
            if (ench.isSupportedItem(stack)) {
                total = total.add(Fraction.getFraction(e.getIntValue(), ench.getMaxLevel()));
            }
        }
        return total.doubleValue();
    }

    public int getLevelCountMatching(ItemStack stack) {
        int total = 0;
        for (Object2IntMap.Entry<Holder<Enchantment>> e : data.object2IntEntrySet()) {
            if (e.getKey().value().isSupportedItem(stack)) {
                total += e.getIntValue();
            }
        }
        return total;
    }


    public int getLevelCount(Holder<Enchantment> enchantment) {
        return data.getInt(enchantment);
    }


    public double getLevels(Holder<Enchantment> enchantment) {
        return getLevels(enchantment, enchantment.value().getMaxLevel());
    }

    public double getLevels(Holder<Enchantment> enchantment, int maxLevel) {
        return (double) data.getInt(enchantment) / maxLevel;
    }

}