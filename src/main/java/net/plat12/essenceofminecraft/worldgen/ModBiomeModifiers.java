package net.plat12.essenceofminecraft.worldgen;

import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.BiomeModifiers;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;

public class ModBiomeModifiers {
    public static final ResourceKey<BiomeModifier> ADD_NATURAL_ANCIENT_DEBRIS = registerKey("add_natural_ancient_debris");
    public static final ResourceKey<BiomeModifier> ADD_SMOKY_IRON_ORE = registerKey("add_smoky_iron_ore");
    public static final ResourceKey<BiomeModifier> ADD_SOUL_POWDER = registerKey("add_soul_powder");
    public static final ResourceKey<BiomeModifier> ADD_SOULSTONE = registerKey("add_soulstone");
    public static final ResourceKey<BiomeModifier> ADD_MEGA_OAK = registerKey("add_mega_oak");
    public static final ResourceKey<BiomeModifier> ADD_MEGA_SWAMP_OAK = registerKey("add_mega_swamp_oak");
    public static final ResourceKey<BiomeModifier> ADD_MEGA_BIRCH = registerKey("add_mega_birch");
    public static final ResourceKey<BiomeModifier> ADD_MEGA_ACACIA = registerKey("add_mega_acacia");
    public static final ResourceKey<BiomeModifier> ADD_MEGA_CHERRY = registerKey("add_mega_cherry");
    public static final ResourceKey<BiomeModifier> ADD_MEGA_MANGROVE = registerKey("add_mega_mangrove");
    public static final ResourceKey<BiomeModifier> ADD_ROOTED_MEGA_AZALEA = registerKey("add_rooted_mega_azalea");
    public static final ResourceKey<BiomeModifier> ADD_MEGA_POPLAR = registerKey("add_mega_poplar");
    public static final ResourceKey<BiomeModifier> ADD_MEGA_CRIMSON_FUNGUS = registerKey("add_mega_crimson_fungus");
    public static final ResourceKey<BiomeModifier> ADD_MEGA_WARPED_FUNGUS = registerKey("add_mega_warped_fungus");


    public static void bootstrap(BootstrapContext<BiomeModifier> context) {
        // CF -> PF -> BM
        var placedFeatures = context.lookup(Registries.PLACED_FEATURE);
        var biomes = context.lookup(Registries.BIOME);


        context.register(ADD_NATURAL_ANCIENT_DEBRIS, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.BASALT_DELTAS)),
                HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.NATURAL_ANCIENT_DEBRIS_PLACED_KEY)),
                GenerationStep.Decoration.UNDERGROUND_ORES));


        context.register(ADD_SMOKY_IRON_ORE, new BiomeModifiers.AddFeaturesBiomeModifier(
                biomes.getOrThrow(BiomeTags.IS_NETHER),
                HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.SMOKY_IRON_ORE_PLACED_KEY)),
                GenerationStep.Decoration.UNDERGROUND_ORES));

        context.register(ADD_SOUL_POWDER, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.SOUL_SAND_VALLEY)),
                HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.SOUL_POWDER_PLACED_KEY)),
                GenerationStep.Decoration.UNDERGROUND_ORES));

        context.register(ADD_SOULSTONE, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.SOUL_SAND_VALLEY)),
                HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.SOULSTONE_PLACED_KEY)),
                GenerationStep.Decoration.UNDERGROUND_ORES));

        context.register(ADD_MEGA_OAK, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.FOREST), biomes.getOrThrow(Biomes.FLOWER_FOREST)),
                HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.MEGA_OAK_PLACED_KEY)),
                GenerationStep.Decoration.VEGETAL_DECORATION));

        context.register(ADD_MEGA_SWAMP_OAK, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.SWAMP)),
                HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.MEGA_SWAMP_OAK_PLACED_KEY)),
                GenerationStep.Decoration.VEGETAL_DECORATION));

        context.register(ADD_MEGA_BIRCH, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.BIRCH_FOREST), biomes.getOrThrow(Biomes.OLD_GROWTH_BIRCH_FOREST)),
                HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.MEGA_BIRCH_PLACED_KEY)),
                GenerationStep.Decoration.VEGETAL_DECORATION));

        context.register(ADD_MEGA_ACACIA, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.SAVANNA), biomes.getOrThrow(Biomes.SAVANNA_PLATEAU)),
                HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.MEGA_ACACIA_PLACED_KEY)),
                GenerationStep.Decoration.VEGETAL_DECORATION));

        context.register(ADD_MEGA_CHERRY, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.CHERRY_GROVE)),
                HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.MEGA_CHERRY_PLACED_KEY)),
                GenerationStep.Decoration.FLUID_SPRINGS));

        context.register(ADD_MEGA_MANGROVE, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.MANGROVE_SWAMP)),
                HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.MEGA_MANGROVE_PLACED_KEY)),
                GenerationStep.Decoration.VEGETAL_DECORATION));

        context.register(ADD_ROOTED_MEGA_AZALEA, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.LUSH_CAVES)),
                HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.ROOTED_MEGA_AZALEA_PLACED_KEY)),
                GenerationStep.Decoration.VEGETAL_DECORATION));

        context.register(ADD_MEGA_POPLAR, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.DAPPLED_FOREST)),
                HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.MEGA_RED_POPLAR_PLACED_KEY),
                        placedFeatures.getOrThrow(ModPlacedFeatures.MEGA_ORANGE_POPLAR_PLACED_KEY),
                        placedFeatures.getOrThrow(ModPlacedFeatures.MEGA_YELLOW_POPLAR_PLACED_KEY)),
                GenerationStep.Decoration.VEGETAL_DECORATION));

        context.register(ADD_MEGA_CRIMSON_FUNGUS, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.CRIMSON_FOREST)),
                HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.MEGA_CRIMSON_FUNGUS_PLACED_KEY)),
                GenerationStep.Decoration.VEGETAL_DECORATION));

        context.register(ADD_MEGA_WARPED_FUNGUS, new BiomeModifiers.AddFeaturesBiomeModifier(
                HolderSet.direct(biomes.getOrThrow(Biomes.WARPED_FOREST)),
                HolderSet.direct(placedFeatures.getOrThrow(ModPlacedFeatures.MEGA_WARPED_FUNGUS_PLACED_KEY)),
                GenerationStep.Decoration.VEGETAL_DECORATION));

    }

    private static ResourceKey<BiomeModifier> registerKey(String name) {
        return ResourceKey.create(NeoForgeRegistries.Keys.BIOME_MODIFIERS, EssenceOfMinecraft.modIdentifier(name));
    }
}
