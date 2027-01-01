package net.plat12.essenceofminecraft.loot.modifier;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.plat12.essenceofminecraft.loot.util.ItemLootConfig;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

import static net.plat12.essenceofminecraft.loot.ModLootOperators.hasSilkTouch;

public class ReplaceLootModifier extends LootModifier {

    public static Supplier<MapCodec<ReplaceLootModifier>> CODEC_SUPPLIER = Suppliers.memoize(() -> RecordCodecBuilder
            .mapCodec(instance -> ReplaceLootModifier.codecStart(instance)
                    .and(Codec.list(ItemLootConfig.CODEC).fieldOf("item_loot_config")
                            .forGetter(replaceLootModifier -> replaceLootModifier.itemLootConfigs))
                    .and(Codec.BOOL.optionalFieldOf("is_archaeology_table", false)
                            .forGetter(replaceLootModifier -> replaceLootModifier.isArchaeologyTable))
                    .apply(instance, (a, b, c, d) -> new ReplaceLootModifier(a, c, d))));
    private final List<ItemLootConfig> itemLootConfigs;
    private final boolean isArchaeologyTable;

    public ReplaceLootModifier(Optional<Holder<LootItemCondition>> conditionsIn, List<ItemLootConfig> itemLootConfigs, boolean isArchaeologyTable) {
        super(conditionsIn, 1000);
        this.itemLootConfigs = itemLootConfigs;
        this.isArchaeologyTable = isArchaeologyTable;
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if (hasSilkTouch(context)) {
            return generatedLoot;
        }

        generatedLoot.clear();

        if (isArchaeologyTable) {
            ItemLootConfig selectedItem = weightedItemSelection(context);

            if (selectedItem != null) {
                generatedLoot.add(new ItemStack(selectedItem.item(), 1));
            }
        } else {
            Holder<Enchantment> looting = context.getLevel().registryAccess().holderOrThrow(Enchantments.LOOTING);
            int lootingLevel = context.getOptional(LootContextParams.ATTACKING_ENTITY) instanceof LivingEntity attacker
                    ? EnchantmentHelper.getEnchantmentLevel(looting, attacker) : 0;
            boolean cooked = context.getOptional(LootContextParams.THIS_ENTITY) instanceof Entity entity
                    && entity.isOnFire()
                    ||
                    context.getOptional(LootContextParams.DIRECT_ATTACKING_ENTITY) instanceof LivingEntity directAttacker
                            && EnchantmentHelper.hasTag(directAttacker.getMainHandItem(), EnchantmentTags.SMELTS_LOOT);
            for (ItemLootConfig itemLootConfig : itemLootConfigs) {
                if (context.getRandom().nextFloat() < itemLootConfig.chance()) {
                    int totalCount =
                            context.getRandom().nextInt(itemLootConfig.maxCount() - itemLootConfig.minCount() + 1)
                                    + itemLootConfig.minCount();
                    if (itemLootConfig.chance() >= 1) {
                        totalCount += Math.round(context.getRandom().nextFloat() * lootingLevel);
                    }
                    int remainingCount = totalCount;

                    while (remainingCount > 0) {
                        int maxStackSize = itemLootConfig.item().getMaxStackSize(new ItemStack(itemLootConfig.item()));
                        int stackCount = Math.min(remainingCount, maxStackSize);
                        ItemStack stack = new ItemStack(itemLootConfig.item(), stackCount);
                        SingleRecipeInput input = new SingleRecipeInput(stack);
                        generatedLoot.add(!cooked ? stack : context.getLevel().recipeAccess()
                                .getRecipeFor(RecipeType.SMELTING, input, context.getLevel())
                                .map(r -> r.value().assemble(input).copyWithCount(stack.getCount()))
                                .orElse(stack));
                        remainingCount -= stackCount;
                    }
                }
            }
        }


        return generatedLoot;
    }

    private ItemLootConfig weightedItemSelection(LootContext context) {
        float totalWeight = itemLootConfigs.stream()
                .map(ItemLootConfig::chance)
                .reduce(0f, Float::sum);

        float randomValue = context.getRandom().nextFloat() * totalWeight;
        float cumulativeWeight = 0;

        List<ItemLootConfig> shuffledItems = new ArrayList<>(itemLootConfigs);
        Collections.shuffle(shuffledItems);

        for (ItemLootConfig itemLootConfig : shuffledItems) {
            cumulativeWeight += itemLootConfig.chance();
            if (randomValue <= cumulativeWeight) {
                return itemLootConfig;
            }
        }

        return null;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC_SUPPLIER.get();
    }

}