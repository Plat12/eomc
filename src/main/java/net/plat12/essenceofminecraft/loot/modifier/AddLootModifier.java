package net.plat12.essenceofminecraft.loot.modifier;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.plat12.essenceofminecraft.loot.util.ItemLootConfig;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Supplier;

import static net.plat12.essenceofminecraft.loot.ModLootOperators.hasSilkTouch;

public class AddLootModifier extends LootModifier {

    public static Supplier<MapCodec<AddLootModifier>> CODEC_SUPPLIER = Suppliers.memoize(() -> RecordCodecBuilder
            .mapCodec(instance -> AddLootModifier.codecStart(instance)
                    .and(Codec.list(ItemLootConfig.CODEC).fieldOf("items_with_chances")
                            .forGetter(addLootModifier -> addLootModifier.itemsWithChances))
                    .and(Codec.BOOL.optionalFieldOf("is_archaeology_table", false)
                            .forGetter(addLootModifier -> addLootModifier.isArchaeologyTable))
                    .apply(instance, (a, b, c, d) -> new AddLootModifier(a, c, d))));

    private final List<ItemLootConfig> itemsWithChances;
    private final boolean isArchaeologyTable;

    public AddLootModifier(Optional<Holder<LootItemCondition>> conditionsIn, List<ItemLootConfig> itemsWithChances, boolean isArchaeologyTable) {
        super(conditionsIn, DEFAULT_PRIORITY);
        this.itemsWithChances = itemsWithChances;
        this.isArchaeologyTable = isArchaeologyTable;
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if (hasSilkTouch(context)) {
            return generatedLoot;
        }
        if (isArchaeologyTable) {
            ItemLootConfig selectedItem = weightedItemSelection(context);
            if (selectedItem != null) {
                generatedLoot.add(new ItemStack(selectedItem.item(), 1));
            }
        } else {
            for (ItemLootConfig ItemLootConfig : itemsWithChances) {
                if (context.getRandom().nextFloat() < ItemLootConfig.chance()) {
                    int remainingCount =
                            context.getRandom().nextInt(ItemLootConfig.maxCount() - ItemLootConfig.minCount() + 1)
                                    + ItemLootConfig.minCount();

                    while (remainingCount > 0) {
                        int maxStackSize = ItemLootConfig.item().getMaxStackSize(new ItemStack(ItemLootConfig.item()));
                        int stackCount = Math.min(remainingCount, maxStackSize);
                        generatedLoot.add(new ItemStack(ItemLootConfig.item(), stackCount));
                        remainingCount -= stackCount;
                    }
                }
            }
        }

        return generatedLoot;
    }

    private ItemLootConfig weightedItemSelection(LootContext context) {
        float totalWeight = itemsWithChances.stream()
                .map(ItemLootConfig::chance)
                .reduce(0f, Float::sum);

        float randomValue = context.getRandom().nextFloat() * totalWeight;
        float cumulativeWeight = 0;

        ArrayList<ItemLootConfig> shuffledItems = new ArrayList<>(itemsWithChances);
        Collections.shuffle(shuffledItems, new Random(context.getRandom().nextLong()));

        for (ItemLootConfig ItemLootConfig : shuffledItems) {
            cumulativeWeight += ItemLootConfig.chance();
            if (randomValue <= cumulativeWeight) {
                return ItemLootConfig;
            }
        }

        return null;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC_SUPPLIER.get();
    }


}
