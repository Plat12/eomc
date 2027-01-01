package net.plat12.essenceofminecraft.loot.modifier;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class ReplaceSpecificLootModifier extends LootModifier {

    public static final Supplier<MapCodec<ReplaceSpecificLootModifier>> CODEC_SUPPLIER = Suppliers.memoize(() ->
            RecordCodecBuilder.mapCodec(instance ->
                    codecStart(instance)
                            .and(BuiltInRegistries.ITEM.byNameCodec().optionalFieldOf("targetItem")
                                    .forGetter(m -> Optional.ofNullable(m.targetItem)))
                            .and(TagKey.codec(Registries.ITEM).optionalFieldOf("targetTag")
                                    .forGetter(m -> Optional.ofNullable(m.targetTag)))
                            .and(BuiltInRegistries.ITEM.byNameCodec().fieldOf("replacementItem")
                                    .forGetter(m -> m.replacementItem))
                            .and(Codec.INT.optionalFieldOf("minCount", -1)
                                    .forGetter(m -> m.minCount))
                            .and(Codec.INT.optionalFieldOf("maxCount", -1)
                                    .forGetter(m -> m.maxCount))
                            .apply(instance, (conditions, ignore, targetItem, targetTag, replacement, minCount, maxCount) ->
                                    new ReplaceSpecificLootModifier(
                                            conditions,
                                            targetItem.orElse(null),
                                            targetTag.orElse(null),
                                            replacement,
                                            minCount,
                                            maxCount
                                    ))
            )
    );

    private final Item targetItem;
    private final TagKey<Item> targetTag;
    private final Item replacementItem;
    private final int minCount;
    private final int maxCount;
    private final boolean hasCount;
    private final boolean hasItem;
    private final boolean hasTag;

    public ReplaceSpecificLootModifier(Optional<Holder<LootItemCondition>> conditionsIn, Item target, TagKey<Item> tag, Item replacement, int minCount, int maxCount) {
        super(conditionsIn, DEFAULT_PRIORITY);
        this.targetItem = target;
        this.targetTag = tag;
        this.replacementItem = replacement;
        this.minCount = minCount;
        this.maxCount = maxCount;
        this.hasCount = minCount >= 0 && maxCount >= minCount;
        hasItem = target != null;
        hasTag = tag != null;
    }

    public ReplaceSpecificLootModifier(Optional<Holder<LootItemCondition>> conditionsIn, Item target, Item replacement) {
        this(conditionsIn, target, null, replacement, -1, -1);
    }

    public ReplaceSpecificLootModifier(Optional<Holder<LootItemCondition>> conditionsIn, Item target, Item replacement, int minCount, int maxCount) {
        this(conditionsIn, target, null, replacement, minCount, maxCount);
    }

    public ReplaceSpecificLootModifier(Optional<Holder<LootItemCondition>> conditionsIn, TagKey<Item> tag, Item replacement) {
        this(conditionsIn, null, tag, replacement, -1, -1);
    }

    public ReplaceSpecificLootModifier(Optional<Holder<LootItemCondition>> conditionsIn, TagKey<Item> tag, Item replacement, int minCount, int maxCount) {
        this(conditionsIn, null, tag, replacement, minCount, maxCount);
    }

    public ReplaceSpecificLootModifier(Optional<Holder<LootItemCondition>> conditionsIn, Item target, Item replacement, int count) {
        this(conditionsIn, target, null, replacement, count, count);
    }

    public ReplaceSpecificLootModifier(Optional<Holder<LootItemCondition>> conditionsIn, TagKey<Item> tag, Item replacement, int count) {
        this(conditionsIn, null, tag, replacement, count, count);
    }

    private ItemStack replace(ItemStack stack, RandomSource random) {
        if (stack.isEmpty() || (!(hasItem && stack.is(targetItem)) && !(hasTag && stack.is(targetTag)))) return stack;
        int stackCount = Math.min(replacementItem.getDefaultMaxStackSize(),
                hasCount ? random.nextIntBetweenInclusive(minCount, maxCount) : stack.getCount());
        return new ItemStack(replacementItem, stackCount);
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        RandomSource random = context.getRandom();
        return generatedLoot.stream().map(s -> this.replace(s, random)).collect(Collectors.toCollection(ObjectArrayList::new));
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC_SUPPLIER.get();
    }
}