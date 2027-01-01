package net.plat12.essenceofminecraft.loot.function;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.enchantment.EnchantmentUtils;
import net.plat12.essenceofminecraft.util.ModUtils;
import net.plat12.essenceofminecraft.util.payload.SyncedStorage;

import java.util.*;

import static net.plat12.essenceofminecraft.enchantment.EnchantmentUtils.getMultiplier;

public class SetEnchantmentsFromSlotFractionFunction extends SetComponentFunction<ItemEnchantments> {

    public static final int MAX_ENCHANTMENTS = 5;
    public static final MapCodec<SetEnchantmentsFromSlotFractionFunction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            commonFields(instance)
                    .and(RegistryCodecs.holderSet(Registries.ENCHANTMENT)
                            .fieldOf("enchantments")
                            .forGetter(f -> f.allowedEnchantments))
                    .and(Codec.DOUBLE.fieldOf("min_slot_fraction").forGetter(f -> f.minSlotFraction))
                    .and(Codec.DOUBLE.fieldOf("max_slot_fraction").forGetter(f -> f.maxSlotFraction))
                    .apply(instance, SetEnchantmentsFromSlotFractionFunction::new)
    );
    private final HolderSet<Enchantment> allowedEnchantments;
    private final double minSlotFraction;
    private final double maxSlotFraction;

    protected SetEnchantmentsFromSlotFractionFunction(Optional<Holder<LootItemCondition>> predicates, HolderSet<Enchantment> allowedEnchantments, double minSlotFraction, double maxSlotFraction) {
        super(predicates);
        this.allowedEnchantments = allowedEnchantments;
        this.minSlotFraction = minSlotFraction;
        this.maxSlotFraction = maxSlotFraction;
    }

    public static LootItemConditionalFunction.Builder<?> builder(HolderSet<Enchantment> allowedEnchantments, double minPower, double maxPower) {
        return simpleBuilder(predicates -> new SetEnchantmentsFromSlotFractionFunction(predicates, allowedEnchantments, minPower, maxPower));
    }

    @Override
    public MapCodec<? extends LootItemConditionalFunction> codec() {
        return CODEC;
    }


    @Override
    protected DataComponentType<ItemEnchantments> type(ItemStack item, LootContext lootContext) {
        return EnchantmentHelper.getComponentType(item);
    }

    @Override
    protected ItemEnchantments generate(ItemStack item, LootContext context) {
        ItemEnchantments.Mutable result = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        RandomSource random = context.getRandom();
        double slotPower = ModConfig.Crafting.Enchanting.Table.LIBRARY_LEVELS_PER_EXTRA_LIBRARY_SLOT.get();
        int targetPower = random.nextIntBetweenInclusive(ModUtils.intRound(minSlotFraction * slotPower), ModUtils.intRound(maxSlotFraction * slotPower));
        List<Holder<Enchantment>> compatibleEnchantments = new ArrayList<>(allowedEnchantments.stream().toList());
        SyncedStorage.filterEnchantmentsForTrader(context, compatibleEnchantments, item);
        Collections.shuffle(compatibleEnchantments, new Random(random.nextLong()));

        double remainingPower = targetPower;

        for (Holder<Enchantment> enchant : compatibleEnchantments) {
            boolean incompatible = result.keySet().stream()
                    .anyMatch(existing -> !Enchantment.areCompatible(enchant, existing));
            if (incompatible) continue;

            final Enchantment enchantment = enchant.value();
            final int minLevel = enchantment.getMinLevel();
            final int maxLevel = enchantment.getMaxLevel();
            final double multiplier = getMultiplier(enchant);

            List<Integer> affordableLevels = new ArrayList<>();
            for (int i = minLevel; i <= maxLevel; i++) {
                if (EnchantmentUtils.getLibraryLevels(i, maxLevel, multiplier) <= remainingPower) {
                    affordableLevels.add(i);
                }
            }

            int chosenLevel;
            double chosenPower;

            if (affordableLevels.isEmpty()) {
                if (result.keySet().isEmpty()) {
                    chosenLevel = minLevel;
                    chosenPower = EnchantmentUtils.getLibraryLevels(minLevel, maxLevel, multiplier);
                } else {
                    continue;
                }
            } else {
                chosenLevel = affordableLevels.get(random.nextInt(affordableLevels.size()));
                chosenPower = EnchantmentUtils.getLibraryLevels(chosenLevel, maxLevel, multiplier);
            }

            result.set(enchant, chosenLevel);
            remainingPower -= chosenPower;

            if (result.keySet().size() >= MAX_ENCHANTMENTS) {
                boolean upgraded = true;
                while (upgraded && remainingPower > 0) {
                    upgraded = false;
                    for (Holder<Enchantment> existing : result.keySet()) {
                        int currentLevel = result.getLevel(existing);
                        int existingMaxLevel = existing.value().getMaxLevel();
                        if (currentLevel >= existingMaxLevel) continue;

                        double existingMultiplier = getMultiplier(existing);
                        double upgradeCost = EnchantmentUtils.getLibraryLevels(currentLevel + 1, existingMaxLevel, existingMultiplier)
                                - EnchantmentUtils.getLibraryLevels(currentLevel, existingMaxLevel, existingMultiplier);

                        if (upgradeCost <= remainingPower) {
                            result.set(existing, currentLevel + 1);
                            remainingPower -= upgradeCost;
                            upgraded = true;
                        }
                    }
                }
                break;
            }
        }

        return result.toImmutable();
    }


}