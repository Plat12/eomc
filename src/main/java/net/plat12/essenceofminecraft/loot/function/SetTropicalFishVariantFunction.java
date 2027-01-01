package net.plat12.essenceofminecraft.loot.function;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.entity.animal.fish.TropicalFish;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.Optional;

public class SetTropicalFishVariantFunction extends LootItemConditionalFunction {

    public static final MapCodec<SetTropicalFishVariantFunction> CODEC =
            RecordCodecBuilder.mapCodec(instance ->
                    commonFields(instance).apply(instance, SetTropicalFishVariantFunction::new));

    protected SetTropicalFishVariantFunction(Optional<Holder<LootItemCondition>> predicates) {
        super(predicates);
    }

    public static LootItemConditionalFunction.Builder<?> builder() {
        return simpleBuilder(SetTropicalFishVariantFunction::new);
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
        RandomSource random = lootContext.getRandom();
        DyeColor[] colors = DyeColor.values();
        itemStack.set(DataComponents.TROPICAL_FISH_PATTERN, Util.getRandom(TropicalFish.Pattern.values(), random));
        itemStack.set(DataComponents.TROPICAL_FISH_BASE_COLOR, Util.getRandom(colors, random));
        itemStack.set(DataComponents.TROPICAL_FISH_PATTERN_COLOR, Util.getRandom(colors, random));
        return itemStack;
    }


}