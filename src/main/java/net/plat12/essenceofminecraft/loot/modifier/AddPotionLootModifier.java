package net.plat12.essenceofminecraft.loot.modifier;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.plat12.essenceofminecraft.crafting.recipe.UniversalPotionRecipe;

import java.util.Optional;
import java.util.function.Supplier;

public class AddPotionLootModifier extends LootModifier {

    public static Supplier<MapCodec<AddPotionLootModifier>> CODEC_SUPPLIER = Suppliers.memoize(() -> RecordCodecBuilder
            .mapCodec(instance ->
                    AddPotionLootModifier.codecStart(instance)
                            .and(Codec.INT.fieldOf("min_count").forGetter(modifier -> modifier.minCount))
                            .and(Codec.INT.fieldOf("max_count").forGetter(modifier -> modifier.maxCount))
                            .and(Codec.DOUBLE.fieldOf("chance").forGetter(modifier -> modifier.chance))
                            .apply(instance, (a, b, c, d, e) -> new AddPotionLootModifier(a, c, d, e))));

    private final int minCount;
    private final int maxCount;
    private final double chance;

    public AddPotionLootModifier(Optional<Holder<LootItemCondition>> conditionsIn, int minCount, int maxCount, double chance) {
        super(conditionsIn, DEFAULT_PRIORITY);
        this.minCount = minCount;
        this.maxCount = maxCount;
        this.chance = chance;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        RandomSource random = context.getRandom();
        if (random.nextDouble() > chance) return generatedLoot;
        PotionContents contents = UniversalPotionRecipe.randomPotion(context.getLevel());
        int roll = random.nextInt(100);
        Item item = roll < 15 ? Items.LINGERING_POTION : roll < 50 ? Items.SPLASH_POTION : Items.POTION;
        ItemStack result = new ItemStack(item, random.nextIntBetweenInclusive(minCount, maxCount));
        result.set(DataComponents.POTION_CONTENTS, contents);
        generatedLoot.add(result);
        return generatedLoot;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC_SUPPLIER.get();
    }
}
