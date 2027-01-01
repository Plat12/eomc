package net.plat12.essenceofminecraft.data.gen.vanilla;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.biome.NetherBiomes;
import net.minecraft.data.worldgen.placement.OrePlacements;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeGenerationSettings;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.carver.WorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

import java.util.ArrayList;
import java.util.List;

public class BiomeOverrides {
    public static void bootstrap(BootstrapContext<Biome> context) {
        HolderGetter<PlacedFeature> features = context.lookup(Registries.PLACED_FEATURE);
        HolderGetter<WorldCarver> carvers = context.lookup(Registries.CARVER);
        context.register(Biomes.BASALT_DELTAS, withoutAncientDebris(NetherBiomes.basaltDeltas(features, carvers)));
        context.register(Biomes.CRIMSON_FOREST, withoutAncientDebris(NetherBiomes.crimsonForest(features, carvers)));
        context.register(Biomes.NETHER_WASTES, withoutAncientDebris(NetherBiomes.netherWastes(features, carvers)));
        context.register(Biomes.SOUL_SAND_VALLEY, withoutAncientDebris(NetherBiomes.soulSandValley(features, carvers)));
        context.register(Biomes.WARPED_FOREST, withoutAncientDebris(NetherBiomes.warpedForest(features, carvers)));
    }

    private static Biome withoutAncientDebris(Biome biome) {
        BiomeGenerationSettings generation = biome.getGenerationSettings();
        List<HolderSet<PlacedFeature>> features = generation.features().stream()
                .<HolderSet<PlacedFeature>>map(step -> HolderSet.direct(step.stream()
                        .filter(feature -> !feature.is(OrePlacements.ORE_ANCIENT_DEBRIS_LARGE) && !feature.is(OrePlacements.ORE_ANCIENT_DEBRIS_SMALL))
                        .toList()))
                .toList();
        return new Biome.BiomeBuilder()
                .hasPrecipitation(biome.hasPrecipitation())
                .temperature(biome.getBaseTemperature())
                .downfall(biome.getModifiedClimateSettings().downfall())
                .putAttributes(biome.getAttributes())
                .specialEffects(biome.getSpecialEffects())
                .generationSettings(new BiomeGenerationSettings(HolderSet.direct(getCarvers(generation)), features))
                .build();
    }

    private static List<Holder<WorldCarver>> getCarvers(BiomeGenerationSettings generation) {
        List<Holder<WorldCarver>> carvers = new ArrayList<>();
        generation.getCarvers().forEach(carvers::add);
        return carvers;
    }
}
