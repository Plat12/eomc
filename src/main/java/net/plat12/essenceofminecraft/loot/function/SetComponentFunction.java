package net.plat12.essenceofminecraft.loot.function;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.functions.LootItemConditionalFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.Optional;
import java.util.function.Function;

public abstract class SetComponentFunction<T> extends LootItemConditionalFunction {

    protected SetComponentFunction(Optional<Holder<LootItemCondition>> predicates) {
        super(predicates);
    }

    protected static <F extends SetComponentFunction<?>> MapCodec<F> makeCodec(
            Function<Optional<Holder<LootItemCondition>>, F> constructor) {
        return RecordCodecBuilder.mapCodec(instance ->
                commonFields(instance).apply(instance, constructor::apply)
        );
    }

    protected abstract DataComponentType<T> type(ItemStack item, LootContext lootContext);

    protected abstract T generate(ItemStack item, LootContext context);

    @Override
    protected void validateCustom(ValidationContext context) {
    }

    @Override
    protected ItemStack run(ItemStack itemStack, LootContext lootContext) {
        itemStack.set(type(itemStack, lootContext), generate(itemStack, lootContext));
        return itemStack;
    }

    public static class ComponentBuilder<T> extends LootItemConditionalFunction.Builder<ComponentBuilder<T>> {

        private final Function<Optional<Holder<LootItemCondition>>, ? extends SetComponentFunction<T>> constructor;

        private ComponentBuilder(Function<Optional<Holder<LootItemCondition>>, ? extends SetComponentFunction<T>> constructor) {
            this.constructor = constructor;
        }

        public static <T> ComponentBuilder<T> of(Function<Optional<Holder<LootItemCondition>>, ? extends SetComponentFunction<T>> constructor) {
            return new ComponentBuilder<>(constructor);
        }

        @Override
        protected ComponentBuilder<T> getThis() {
            return this;
        }

        @Override
        public LootItemFunction build() {
            return constructor.apply(getCondition());
        }
    }
}
