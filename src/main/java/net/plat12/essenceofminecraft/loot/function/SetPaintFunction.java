package net.plat12.essenceofminecraft.loot.function;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.plat12.essenceofminecraft.crafting.recipe.PaintRecipe;
import net.plat12.essenceofminecraft.data.component.components.canvas.Paint;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public class SetPaintFunction extends LootItemConditionalFunction {

    public static final MapCodec<SetPaintFunction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            commonFields(instance)
                    .apply(instance, SetPaintFunction::new)
    );
    private static final int MAX_DYE_COUNT = 5;

    protected SetPaintFunction(Optional<Holder<LootItemCondition>> predicates) {
        super(predicates);
    }

    public static LootItemConditionalFunction.Builder<?> builder() {
        return simpleBuilder(SetPaintFunction::new);
    }

    @Override
    public MapCodec<SetPaintFunction> codec() {
        return CODEC;
    }

    @Override
    protected void validateCustom(ValidationContext context) {
    }

    @Override
    protected ItemStack run(ItemStack itemStack, LootContext lootContext) {
        RandomSource random = lootContext.getRandom();
        DyeColor[] dyeColors = DyeColor.values();
        int dyeColorCount = dyeColors.length;
        int dyeCount = random.nextIntBetweenInclusive(1, MAX_DYE_COUNT);
        Map<DyeColor, Integer> colorCounts = new LinkedHashMap<>();
        for (int i = 0; i < dyeCount; i++) {
            DyeColor color = dyeColors[random.nextInt(dyeColorCount)];
            colorCounts.merge(color, 1, Integer::sum);
        }

        return PaintRecipe.createPaintFromColorMap(colorCounts, false, dyeCount * Paint.DURABILITY_PER_DYE, 0);
    }
}