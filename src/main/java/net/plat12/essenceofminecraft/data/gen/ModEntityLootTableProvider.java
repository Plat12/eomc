package net.plat12.essenceofminecraft.data.gen;

import net.minecraft.core.Holder;
import net.minecraft.data.loot.EntityLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceWithEnchantedBonusCondition;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.plat12.essenceofminecraft.entity.ModEntities;
import net.plat12.essenceofminecraft.item.ModItems;

import java.util.stream.Stream;

public class ModEntityLootTableProvider extends EntityLootSubProvider {
    protected ModEntityLootTableProvider(LootTableSubProvider.Context output) {
        super(FeatureFlags.REGISTRY.allFlags(), output);
    }

    @Override
    public void generate() {
        add(ModEntities.RAISER.get(), LootTable.lootTable()
                .withPool(monsterDrop(Items.ROTTEN_FLESH))
                .withPool(monsterDrop(Items.GUNPOWDER))
                .withPool(LootPool.lootPool()
                        .add(LootItem.lootTableItem(ModItems.RAISER_CORTEX))
                        .when(() -> new LootItemRandomChanceWithEnchantedBonusCondition(0.1F, LevelBasedValue.perLevel(0.11F, 0.01F),
                                this.enchantments.getOrThrow(Enchantments.LOOTING)))));
    }

    private LootPool.Builder monsterDrop(Item item) {
        return LootPool.lootPool()
                .add(LootItem.lootTableItem(item)
                        .apply(SetItemCountFunction.setCount(ContextIntProviders.between(0, 2)))
                        .apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.enchantments, ContextFloatProviders.between(0, 1))))
                .when(LootItemRandomChanceCondition.randomChance(2F / 3F));
    }

    @Override
    protected Stream<Holder.Reference<EntityType<?>>> getKnownEntityTypes() {
        return Stream.of(this.entityTypes.getOrThrow(ModEntities.RAISER.key()));
    }
}
