package net.plat12.essenceofminecraft.loot.function;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.plat12.essenceofminecraft.crafting.recipe.UniversalPotionRecipe;

import java.util.Optional;

public class SetPotionContentsFunction extends SetComponentFunction<PotionContents> {

    public static final MapCodec<SetPotionContentsFunction> CODEC = makeCodec(SetPotionContentsFunction::new);

    protected SetPotionContentsFunction(Optional<Holder<LootItemCondition>> predicates) {
        super(predicates);
    }

    public static Builder<?> builder() {
        return simpleBuilder(SetPotionContentsFunction::new);
    }

    @Override
    public MapCodec<? extends LootItemConditionalFunction> codec() {
        return CODEC;
    }

    @Override
    protected DataComponentType<PotionContents> type(ItemStack item, LootContext lootContext) {
        return DataComponents.POTION_CONTENTS;
    }

    @Override
    protected PotionContents generate(ItemStack item, LootContext context) {
        return UniversalPotionRecipe.randomPotion(context.getLevel());
    }


}