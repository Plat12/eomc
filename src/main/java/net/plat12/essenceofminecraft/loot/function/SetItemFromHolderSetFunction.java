package net.plat12.essenceofminecraft.loot.function;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.Optional;

public class SetItemFromHolderSetFunction extends LootItemConditionalFunction {

    public static final MapCodec<SetItemFromHolderSetFunction> CODEC = RecordCodecBuilder.mapCodec(instance ->
            commonFields(instance)
                    .and(RegistryCodecs.holderSet(Registries.ITEM)
                            .fieldOf("items")
                            .forGetter(f -> f.items))
                    .apply(instance, SetItemFromHolderSetFunction::new)
    );

    public final HolderSet<Item> items;

    protected SetItemFromHolderSetFunction(Optional<Holder<LootItemCondition>> predicates, HolderSet<Item> items) {
        super(predicates);
        this.items = items;
    }

    public static LootItemConditionalFunction.Builder<?> builder(HolderSet<Item> items) {
        return simpleBuilder(predicates -> new SetItemFromHolderSetFunction(predicates, items));
    }

    @Override
    public MapCodec<SetItemFromHolderSetFunction> codec() {
        return CODEC;
    }

    @Override
    protected void validateCustom(ValidationContext context) {
    }

    @Override
    protected ItemStack run(ItemStack itemStack, LootContext lootContext) {
        Item item = items.getRandomElement(lootContext.getRandom()).map(Holder::value).orElse(null);
        return item == null ? itemStack : itemStack.transmuteCopy(item);
    }
}