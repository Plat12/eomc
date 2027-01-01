package net.plat12.essenceofminecraft.loot.function;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;

import java.util.Optional;

public class SetStoredEssenceFunction extends SetComponentFunction<Integer> {

    public static final MapCodec<SetStoredEssenceFunction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            commonFields(instance)
                    .and(instance.group(
                            Codec.INT.fieldOf("min").forGetter(f -> f.min),
                            Codec.INT.fieldOf("max").forGetter(f -> f.max)
                    ))
                    .apply(instance, SetStoredEssenceFunction::new)
    );

    private final int min;
    private final int max;

    protected SetStoredEssenceFunction(Optional<Holder<LootItemCondition>> predicates, int min, int max) {
        super(predicates);
        this.min = min;
        this.max = max;
    }

    public static ComponentBuilder<Integer> builder(int min, int max) {
        return ComponentBuilder.of(predicates -> new SetStoredEssenceFunction(predicates, min, max));
    }

    @Override
    protected DataComponentType<Integer> type(ItemStack item, LootContext context) {
        return ModDataComponents.STORED_ESSENCE.get();
    }

    @Override
    protected Integer generate(ItemStack item, LootContext context) {
        return context.getRandom().nextIntBetweenInclusive(min, max);
    }

    @Override
    public MapCodec<SetStoredEssenceFunction> codec() {
        return CODEC;
    }
}