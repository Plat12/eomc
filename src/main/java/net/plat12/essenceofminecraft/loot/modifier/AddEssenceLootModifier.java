package net.plat12.essenceofminecraft.loot.modifier;

import com.google.common.base.Suppliers;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import net.plat12.essenceofminecraft.data.component.ModDataComponents;
import net.plat12.essenceofminecraft.data.gen.config.ModConfig;
import net.plat12.essenceofminecraft.loot.util.EssenceLootConfig;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;


public class AddEssenceLootModifier extends LootModifier {

    public static Supplier<MapCodec<AddEssenceLootModifier>> CODEC_SUPPLIER = Suppliers.memoize(() -> RecordCodecBuilder
            .mapCodec(instance ->
                    AddEssenceLootModifier.codecStart(instance)
                            .and(EssenceLootConfig.CODEC.fieldOf("config").forGetter(modifier ->
                                    new EssenceLootConfig(modifier.minEssence, modifier.maxEssence, modifier.chance)))
                            .apply(instance, (a, b, c) -> new AddEssenceLootModifier(a, c))));

    private final int minEssence;
    private final int maxEssence;
    private final float chance;

    public AddEssenceLootModifier(Optional<Holder<LootItemCondition>> conditionsIn, EssenceLootConfig config) {
        super(conditionsIn, DEFAULT_PRIORITY);
        this.minEssence = config.minEssence();
        this.maxEssence = config.maxEssence();
        this.chance = config.chance();
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        RandomSource random = context.getRandom();

        if (random.nextFloat() > chance) {
            return generatedLoot;
        }

        int totalEssence = random.nextIntBetweenInclusive(minEssence, maxEssence);
        if (totalEssence <= 0) {
            return generatedLoot;
        }

        int capacity = ModConfig.Crafting.Enchanting.BOTTLE_ESSENCE_CAPACITY.getAsInt();
        int bottles = Math.ceilDiv(totalEssence, capacity);
        List<Integer> essencePerBottle = distributeEssence(totalEssence, bottles, capacity, random);

        for (int essenceAmount : essencePerBottle) {
            if (essenceAmount > 0) {
                generatedLoot.add(createBottle(essenceAmount));
            }
        }

        return generatedLoot;
    }

    private List<Integer> distributeEssence(int totalEssence, int numBottles, int capacity, RandomSource random) {
        List<Integer> distribution = new ArrayList<>(numBottles);

        for (int i = 0; i < numBottles; i++) {
            distribution.add(0);
        }

        int remainingEssence = totalEssence;

        while (remainingEssence > 0) {
            List<Integer> availableBottles = new ArrayList<>();
            for (int i = 0; i < numBottles; i++) {
                if (distribution.get(i) < capacity) {
                    availableBottles.add(i);
                }
            }

            if (availableBottles.isEmpty()) {
                break;
            }

            int bottleIndex = availableBottles.get(random.nextInt(availableBottles.size()));

            int currentEssence = distribution.get(bottleIndex);
            int maxCanAdd = Math.min(remainingEssence, capacity - currentEssence);

            int essenceToAdd = random.nextIntBetweenInclusive(1, Math.min(maxCanAdd, remainingEssence));

            distribution.set(bottleIndex, currentEssence + essenceToAdd);
            remainingEssence -= essenceToAdd;
        }

        return distribution;
    }

    private ItemStack createBottle(int essenceAmount) {
        ItemStack bottle = new ItemStack(Items.EXPERIENCE_BOTTLE);
        bottle.set(ModDataComponents.STORED_ESSENCE, essenceAmount);
        return bottle;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC_SUPPLIER.get();
    }
}
