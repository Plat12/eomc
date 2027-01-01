package net.plat12.essenceofminecraft.loot.function;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.animal.axolotl.Axolotl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.Optional;

public class SetAxolotlVariantFunction extends SetComponentFunction<Axolotl.Variant> {

    public static final MapCodec<SetAxolotlVariantFunction> CODEC = makeCodec(SetAxolotlVariantFunction::new);

    protected SetAxolotlVariantFunction(Optional<Holder<LootItemCondition>> predicates) {
        super(predicates);
    }

    public static LootItemConditionalFunction.Builder<?> builder() {
        return simpleBuilder(SetAxolotlVariantFunction::new);
    }

    @Override
    public MapCodec<? extends LootItemConditionalFunction> codec() {
        return CODEC;
    }

    @Override
    protected DataComponentType<Axolotl.Variant> type(ItemStack item, LootContext lootContext) {
        return DataComponents.AXOLOTL_VARIANT;
    }

    @Override
    protected Axolotl.Variant generate(ItemStack item, LootContext context) {
        return Axolotl.Variant.getCommonSpawnVariant(context.getLevel().getRandom());
    }


}