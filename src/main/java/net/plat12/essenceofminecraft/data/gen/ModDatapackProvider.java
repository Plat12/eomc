package net.plat12.essenceofminecraft.data.gen;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.LootPredicates;
import net.minecraft.world.level.storage.loot.providers.number.ints.ConditionalValue;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.neoforged.neoforge.data.event.DatapackRegistryGatherer;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.data.gen.advancement.ModAdvancements;
import net.plat12.essenceofminecraft.data.gen.recipe.ModRecipeProvider;
import net.plat12.essenceofminecraft.data.gen.vanilla.*;
import net.plat12.essenceofminecraft.data.gen.villager.ModVillagerTrades;
import net.plat12.essenceofminecraft.enchantment.ModEnchantments;
import net.plat12.essenceofminecraft.item.ModTrimMaterials;
import net.plat12.essenceofminecraft.sound.ModJukeboxSongs;
import net.plat12.essenceofminecraft.sound.ModSounds;
import net.plat12.essenceofminecraft.util.misc.CustomDifficultyInstance;
import net.plat12.essenceofminecraft.worldgen.ModBiomeModifiers;
import net.plat12.essenceofminecraft.worldgen.ModConfiguredFeatures;
import net.plat12.essenceofminecraft.worldgen.ModPlacedFeatures;

public class ModDatapackProvider {
    public static void addEntries(DatapackRegistryGatherer gatherer) {
        gatherer.add(Registries.BLOCK_SOUND_SET, ModSounds::bootstrapBlockSoundSets)
                .add(Registries.FEATURE, context -> {
                    ModConfiguredFeatures.bootstrap(context);
                    TreeOverrides.bootstrap(context);
                })
                .add(Registries.PLACED_FEATURE, ModPlacedFeatures::bootstrap)
                .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, ModBiomeModifiers::bootstrap)
                .add(Registries.ENCHANTMENT, context -> {
                    ModEnchantments.bootstrap(context);
                    EnchantmentOverrides.bootstrap(context);
                })
                .add(Registries.JUKEBOX_SONG, ModJukeboxSongs::bootstrap)
                .add(Registries.TRIM_MATERIAL, ModTrimMaterials::bootstrap)
                .add(Registries.DAMAGE_TYPE, ModDamageTypes::bootstrap)
                .add(Registries.PAINTING_VARIANT, PaintingVariantOverrides::bootstrap)
                .add(Registries.NOISE, context -> context.register(CustomDifficultyInstance.DIFFICULTY_NOISE,
                        NormalNoise.builder().setBaseOctave(-8).setOctaveCount(2).build()))
                .add(Registries.BIOME, BiomeOverrides::bootstrap)
                .add(Registries.DISPENSE_BEHAVIOR, DispenseBehaviorOverrides::bootstrap)
                .add(Registries.PROCESSOR_LIST, VillageProcessorOverrides::bootstrap)
                .add(Registries.TEMPLATE_POOL, VillagePoolOverrides::bootstrap)
                .add(Registries.VILLAGER_TRADE, ModVillagerTrades::bootstrapTrades)
                .add(Registries.TRADE_SET, ModVillagerTrades::bootstrapTradeSets)
                .add(Registries.CONTEXT_INT_PROVIDER, context -> {
                    HolderGetter<ContextIntProvider> providers = context.lookup(Registries.CONTEXT_INT_PROVIDER);
                    ConditionalValue burnTimeDivisor = new ConditionalValue(
                            context.lookup(Registries.PREDICATE).getOrThrow(LootPredicates.FAST_FURNACE),
                            providers.getOrThrow(ContextIntProviders.COOKING_FAST_BURN_TIME_REDUCTION_FACTOR),
                            providers.getOrThrow(ContextIntProviders.COOKING_NORMAL_BURN_TIME_REDUCTION_FACTOR));
                    context.register(ModBlocks.COMPACTED_LEAF_LITTER_BURN_TIME,
                            ContextIntProviders.div(ContextIntProviders.exactly(900), Holder.direct(burnTimeDivisor)).value());
                })
                .lootTable(new LootTableProvider.SubProviderEntry(ModBlockLootTableProvider::new, LootContextParamSets.BLOCK),
                        new LootTableProvider.SubProviderEntry(ModEntityLootTableProvider::new, LootContextParamSets.ENTITY))
                .recipe(ModRecipeProvider::new)
                .advancement(ModAdvancements.ModAdvancementGenerator::new, VanillaAdvancementOverrides::new);
    }
}
