package net.plat12.essenceofminecraft.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.data.worldgen.placement.VegetationPlacements;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.VerticalAnchor;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.placement.*;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;

import java.util.List;

public class ModPlacedFeatures {
    public static final ResourceKey<PlacedFeature> NATURAL_ANCIENT_DEBRIS_PLACED_KEY = registerKey("natural_ancient_debris_placed");
    public static final ResourceKey<PlacedFeature> SMOKY_IRON_ORE_PLACED_KEY = registerKey("smoky_iron_ore_placed");
    public static final ResourceKey<PlacedFeature> SOUL_POWDER_PLACED_KEY = registerKey("soul_powder_placed");
    public static final ResourceKey<PlacedFeature> SOULSTONE_PLACED_KEY = registerKey("soulstone_placed");
    public static final ResourceKey<PlacedFeature> MEGA_OAK_PLACED_KEY = registerKey("mega_oak_placed");
    public static final ResourceKey<PlacedFeature> MEGA_SWAMP_OAK_PLACED_KEY = registerKey("mega_swamp_oak_placed");
    public static final ResourceKey<PlacedFeature> MEGA_BIRCH_PLACED_KEY = registerKey("mega_birch_placed");
    public static final ResourceKey<PlacedFeature> MEGA_ACACIA_PLACED_KEY = registerKey("mega_acacia_placed");
    public static final ResourceKey<PlacedFeature> MEGA_CHERRY_PLACED_KEY = registerKey("mega_cherry_placed");
    public static final ResourceKey<PlacedFeature> MEGA_MANGROVE_PLACED_KEY = registerKey("mega_mangrove_placed");
    public static final ResourceKey<PlacedFeature> ROOTED_MEGA_AZALEA_PLACED_KEY = registerKey("rooted_mega_azalea_placed");
    public static final ResourceKey<PlacedFeature> MEGA_RED_POPLAR_PLACED_KEY = registerKey("mega_red_poplar_placed");
    public static final ResourceKey<PlacedFeature> MEGA_ORANGE_POPLAR_PLACED_KEY = registerKey("mega_orange_poplar_placed");
    public static final ResourceKey<PlacedFeature> MEGA_YELLOW_POPLAR_PLACED_KEY = registerKey("mega_yellow_poplar_placed");
    public static final ResourceKey<PlacedFeature> MEGA_CRIMSON_FUNGUS_PLACED_KEY = registerKey("mega_crimson_fungus_placed");
    public static final ResourceKey<PlacedFeature> MEGA_WARPED_FUNGUS_PLACED_KEY = registerKey("mega_warped_fungus_placed");


    public static void bootstrap(BootstrapContext<PlacedFeature> context) {
        var configuredFeatures = context.lookup(Registries.FEATURE);
        register(context, NATURAL_ANCIENT_DEBRIS_PLACED_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.NATURAL_ANCIENT_DEBRIS_KEY),
                ModOrePlacement.commonOrePlacement(4,
                        HeightRangePlacement.triangle(VerticalAnchor.absolute(0),
                                VerticalAnchor.absolute(120))));
        register(context, SMOKY_IRON_ORE_PLACED_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.SMOKY_IRON_ORE_KEY),
                ModOrePlacement.commonOrePlacement(40,
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(0),
                                VerticalAnchor.absolute(125))));
        register(context, SOUL_POWDER_PLACED_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.SOUL_POWDER_KEY),
                ModOrePlacement.commonOrePlacement(10,
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(0),
                                VerticalAnchor.absolute(125))));
        register(context, SOULSTONE_PLACED_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.SOULSTONE_KEY),
                ModOrePlacement.commonOrePlacement(10,
                        HeightRangePlacement.uniform(VerticalAnchor.absolute(0),
                                VerticalAnchor.absolute(125))));

        register(context, MEGA_OAK_PLACED_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.MEGA_OAK_KEY),
                VegetationPlacements.treePlacement(RarityFilter.onAverageOnceEvery(24), Blocks.OAK_SAPLING));
        register(context, MEGA_SWAMP_OAK_PLACED_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.MEGA_SWAMP_OAK_KEY),
                List.of(RarityFilter.onAverageOnceEvery(80), InSquarePlacement.spread(), SurfaceWaterDepthFilter.forMaxDepth(2),
                        PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, BiomeFilter.biome(),
                        BlockPredicateFilter.forPredicate(BlockPredicate.wouldSurvive(Blocks.OAK_SAPLING))));
        register(context, MEGA_BIRCH_PLACED_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.MEGA_BIRCH_KEY),
                VegetationPlacements.treePlacement(RarityFilter.onAverageOnceEvery(24), Blocks.BIRCH_SAPLING));
        register(context, MEGA_ACACIA_PLACED_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.MEGA_ACACIA_KEY),
                VegetationPlacements.treePlacement(RarityFilter.onAverageOnceEvery(120), Blocks.ACACIA_SAPLING));
        register(context, MEGA_CHERRY_PLACED_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.MEGA_CHERRY_KEY),
                VegetationPlacements.treePlacement(RarityFilter.onAverageOnceEvery(24), Blocks.CHERRY_SAPLING));
        register(context, MEGA_MANGROVE_PLACED_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.MEGA_MANGROVE_KEY),
                List.of(RarityFilter.onAverageOnceEvery(16), InSquarePlacement.spread(), SurfaceWaterDepthFilter.forMaxDepth(5),
                        PlacementUtils.HEIGHTMAP_OCEAN_FLOOR, BiomeFilter.biome(),
                        BlockPredicateFilter.forPredicate(BlockPredicate.wouldSurvive(Blocks.MANGROVE_PROPAGULE))));
        register(context, ROOTED_MEGA_AZALEA_PLACED_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.ROOTED_MEGA_AZALEA_KEY),
                List.of(RarityFilter.onAverageOnceEvery(12), InSquarePlacement.spread(), PlacementUtils.RANGE_BOTTOM_TO_MAX_TERRAIN_HEIGHT,
                        EnvironmentScanPlacement.scanningFor(Direction.UP, BlockPredicate.solid(), BlockPredicate.ONLY_IN_AIR_PREDICATE, 12),
                        OffsetPlacement.vertical(ConstantInt.of(-1)), BiomeFilter.biome()));
        register(context, MEGA_RED_POPLAR_PLACED_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.MEGA_RED_POPLAR_KEY),
                VegetationPlacements.treePlacement(RarityFilter.onAverageOnceEvery(72), Blocks.POPLAR_SAPLING));
        register(context, MEGA_ORANGE_POPLAR_PLACED_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.MEGA_ORANGE_POPLAR_KEY),
                VegetationPlacements.treePlacement(RarityFilter.onAverageOnceEvery(72), Blocks.POPLAR_SAPLING));
        register(context, MEGA_YELLOW_POPLAR_PLACED_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.MEGA_YELLOW_POPLAR_KEY),
                VegetationPlacements.treePlacement(RarityFilter.onAverageOnceEvery(72), Blocks.POPLAR_SAPLING));
        register(context, MEGA_CRIMSON_FUNGUS_PLACED_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.MEGA_CRIMSON_FUNGUS_KEY),
                List.of(RarityFilter.onAverageOnceEvery(20), CountOnEveryLayerPlacement.of(1), BiomeFilter.biome(),
                        BlockPredicateFilter.forPredicate(BlockPredicate.matchesBlocks(Direction.DOWN, Blocks.CRIMSON_NYLIUM))));
        register(context, MEGA_WARPED_FUNGUS_PLACED_KEY, configuredFeatures.getOrThrow(ModConfiguredFeatures.MEGA_WARPED_FUNGUS_KEY),
                List.of(RarityFilter.onAverageOnceEvery(20), CountOnEveryLayerPlacement.of(1), BiomeFilter.biome(),
                        BlockPredicateFilter.forPredicate(BlockPredicate.matchesBlocks(Direction.DOWN, Blocks.WARPED_NYLIUM))));
    }

    private static ResourceKey<PlacedFeature> registerKey(String name) {
        return ResourceKey.create(Registries.PLACED_FEATURE, EssenceOfMinecraft.modIdentifier(name));
    }

    private static void register(BootstrapContext<PlacedFeature> context, ResourceKey<PlacedFeature> key, Holder<Feature> configuration,
                                 List<PlacementModifier> modifiers) {
        context.register(key, new PlacedFeature(configuration, List.copyOf(modifiers)));
    }
}
