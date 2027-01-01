package net.plat12.essenceofminecraft.loot.function;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.plat12.essenceofminecraft.registry.HolderHelper;

import java.util.HashSet;
import java.util.Optional;
import java.util.stream.Collectors;

import static net.plat12.essenceofminecraft.registry.HolderHelper.intersect;

public class TraderEnchantRandomlyFunction extends LootItemConditionalFunction {

    public static final MapCodec<TraderEnchantRandomlyFunction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            commonFields(instance)
                    .and(Codec.BOOL.optionalFieldOf("allow_treasure", false)
                            .forGetter(f -> f.allowTreasure))
                    .and(Codec.INT.optionalFieldOf("count", 1)
                            .forGetter(f -> f.count))
                    .apply(instance, TraderEnchantRandomlyFunction::new)
    );
    private final boolean allowTreasure;
    private final int count;

    protected TraderEnchantRandomlyFunction(Optional<Holder<LootItemCondition>> predicates, boolean allowTreasure, int count) {
        super(predicates);
        this.allowTreasure = allowTreasure;
        this.count = Math.max(1, count);
    }

    public static LootItemConditionalFunction.Builder<?> builder(boolean allowTreasure, int count) {
        return simpleBuilder(predicates -> new TraderEnchantRandomlyFunction(predicates, allowTreasure, count));
    }


    @Override
    public MapCodec<? extends LootItemConditionalFunction> codec() {
        return CODEC;
    }

    @Override
    protected void validateCustom(ValidationContext context) {
    }

    @Override
    protected ItemStack run(ItemStack itemStack, LootContext lootContext) {
        if (itemStack.is(Items.BOOK)) {
            itemStack = new ItemStack(Items.ENCHANTED_BOOK);
        }

        HolderHelper helper = HolderHelper.create(lootContext.getLevel());
        HashSet<Holder<Enchantment>> enchantments = helper.subtract(
                        intersect(helper.holderSet(EnchantmentTags.TRADEABLE),
                                allowTreasure ? helper.any(Registries.ENCHANTMENT) : helper.holderSet(EnchantmentTags.NON_TREASURE)
                        ),
                        helper.holderSet(EnchantmentTags.CURSE))
                .stream().collect(Collectors.toCollection(HashSet::new));
        RandomSource random = lootContext.getRandom();


        for (int i = 0; i < count; i++) {
            ItemEnchantments currentEnchantments = EnchantmentHelper.getEnchantmentsForCrafting(itemStack);
            enchantments.removeIf(e -> !EnchantmentHelper.isEnchantmentCompatible(currentEnchantments.keySet(), e));
            if (enchantments.isEmpty()) break;

            int totalWeight = enchantments.stream().mapToInt(e -> e.value().getWeight()).sum();
            if (totalWeight <= 0) break;

            int roll = random.nextInt(totalWeight);
            Holder<Enchantment> chosenHolder = null;
            for (Holder<Enchantment> enchantment : enchantments) {
                roll -= enchantment.value().getWeight();
                if (roll < 0) {
                    chosenHolder = enchantment;
                    break;
                }
            }
            if (chosenHolder == null) break;

            Enchantment chosenEnchantment = chosenHolder.value();
            int level = Mth.nextInt(random, chosenEnchantment.getMinLevel(), chosenEnchantment.getMaxLevel());
            itemStack.enchant(chosenHolder, level);
            enchantments.remove(chosenHolder);
        }

        return itemStack;
    }
}
