package net.plat12.essenceofminecraft.loot.function;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.registry.arrow.ArrowPartRegistry;
import net.plat12.essenceofminecraft.registry.arrow.ArrowParts;

import java.util.Optional;

public class SetArrowPartsFunction extends SetComponentFunction<ArrowParts> {

    public static final MapCodec<SetArrowPartsFunction> CODEC = makeCodec(SetArrowPartsFunction::new);

    protected SetArrowPartsFunction(Optional<Holder<LootItemCondition>> predicates) {
        super(predicates);
    }

    public static LootItemConditionalFunction.Builder<?> builder() {
        return simpleBuilder(SetArrowPartsFunction::new);
    }

    @Override
    public MapCodec<? extends LootItemConditionalFunction> codec() {
        return CODEC;
    }

    @Override
    protected DataComponentType<ArrowParts> type(ItemStack item, LootContext lootContext) {
        return ModDataComponents.ARROW_PARTS.get();
    }

    @Override
    protected ArrowParts generate(ItemStack item, LootContext context) {
        return ArrowPartRegistry.randomArrowParts(context.getRandom());
    }


}