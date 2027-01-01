package net.plat12.essenceofminecraft.worldgen;

import com.google.common.collect.ImmutableList;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BlockStateProviders;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.placement.PlacementUtils;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.random.WeightedList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerBedBlock;
import net.minecraft.world.level.block.MangrovePropaguleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.blockpredicates.BlockPredicate;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.OreFeature;
import net.minecraft.world.level.levelgen.feature.RootSystemFeature;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.featuresize.ThreeLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.CherryFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.rootplacers.AboveRootPlacement;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RandomizedIntStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.RuleBasedStateProvider;
import net.minecraft.world.level.levelgen.feature.stateproviders.WeightedStateProvider;
import net.minecraft.world.level.levelgen.feature.treedecorators.*;
import net.minecraft.world.level.levelgen.structure.templatesystem.BlockMatchTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.block.ModBlocks;
import net.plat12.essenceofminecraft.data.gen.tag.ModTags;
import net.plat12.essenceofminecraft.worldgen.tree.MegaFungusFeature;
import net.plat12.essenceofminecraft.worldgen.tree.placers.foliage.ClumpFoliagePlacer;
import net.plat12.essenceofminecraft.worldgen.tree.placers.foliage.DroopingFoliagePlacer;
import net.plat12.essenceofminecraft.worldgen.tree.placers.foliage.SicklyFoliagePlacer;
import net.plat12.essenceofminecraft.worldgen.tree.placers.foliage.UmbrellaFoliagePlacer;
import net.plat12.essenceofminecraft.worldgen.tree.placers.root.StiltRootPlacer;
import net.plat12.essenceofminecraft.worldgen.tree.placers.trunk.GiantAcaciaTrunkPlacer;
import net.plat12.essenceofminecraft.worldgen.tree.placers.trunk.GiantBranchingTrunkPlacer;
import net.plat12.essenceofminecraft.worldgen.tree.placers.trunk.GiantBranchingTrunkPlacer.BranchShape;
import net.plat12.essenceofminecraft.worldgen.tree.placers.trunk.GiantBranchingTrunkPlacer.TrunkShape;
import net.plat12.essenceofminecraft.worldgen.tree.placers.trunk.PaleOakTrunkPlacer;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

import static net.plat12.essenceofminecraft.worldgen.tree.placers.ModTreePlacers.createStraightBlobTree;

public class ModConfiguredFeatures {

    public static final ResourceKey<Feature> SMOKY_IRON_ORE_KEY = registerKey("smoky_iron_ore");
    public static final ResourceKey<Feature> SOUL_POWDER_KEY = registerKey("soul_powder");
    public static final ResourceKey<Feature> SOULSTONE_KEY = registerKey("soulstone");
    public static final ResourceKey<Feature> PALE_OAK_SINGLE_KEY = registerKey("pale_oak_single");
    public static final ResourceKey<Feature> DARK_OAK_SINGLE_KEY = registerKey("dark_oak_single");
    public static final ResourceKey<Feature> MEGA_OAK_KEY = registerKey("mega_oak");
    public static final ResourceKey<Feature> MEGA_SWAMP_OAK_KEY = registerKey("mega_swamp_oak");
    public static final ResourceKey<Feature> MEGA_BIRCH_KEY = registerKey("mega_birch");
    public static final ResourceKey<Feature> MEGA_ACACIA_KEY = registerKey("mega_acacia");
    public static final ResourceKey<Feature> MEGA_CHERRY_KEY = registerKey("mega_cherry");
    public static final ResourceKey<Feature> MEGA_MANGROVE_KEY = registerKey("mega_mangrove");
    public static final ResourceKey<Feature> MEGA_AZALEA_KEY = registerKey("mega_azalea");
    public static final ResourceKey<Feature> ROOTED_MEGA_AZALEA_KEY = registerKey("rooted_mega_azalea");
    public static final ResourceKey<Feature> MEGA_RED_POPLAR_KEY = registerKey("mega_red_poplar");
    public static final ResourceKey<Feature> MEGA_ORANGE_POPLAR_KEY = registerKey("mega_orange_poplar");
    public static final ResourceKey<Feature> MEGA_YELLOW_POPLAR_KEY = registerKey("mega_yellow_poplar");
    public static final ResourceKey<Feature> MEGA_CRIMSON_FUNGUS_KEY = registerKey("mega_crimson_fungus");
    public static final ResourceKey<Feature> MEGA_WARPED_FUNGUS_KEY = registerKey("mega_warped_fungus");
    public static final ResourceKey<Feature> NATURAL_ANCIENT_DEBRIS_KEY = registerKey("natural_ancient_debris");

    public static void bootstrap(BootstrapContext<Feature> context) {
        Holder<BlockStateProvider> soilBeneathTree = context.lookup(Registries.BLOCK_STATE_PROVIDER)
                .getOrThrow(BlockStateProviders.SOIL_BENEATH_TREE);
        RuleTest basaltReplaceables = new BlockMatchTest(Blocks.BASALT);
        RuleTest blackstoneReplaceables = new BlockMatchTest(Blocks.BLACKSTONE);
        RuleTest soulSandValleyReplaceables = new TagMatchTest(ModTags.Blocks.SOUL_SAND_VALLEY_ORE_REPLACEABLES);

        context.register(NATURAL_ANCIENT_DEBRIS_KEY,
                new OreFeature(basaltReplaceables, ModBlocks.NATURAL_ANCIENT_DEBRIS.get().defaultBlockState(), 9));
        context.register(SMOKY_IRON_ORE_KEY,
                new OreFeature(blackstoneReplaceables, ModBlocks.SMOKY_IRON_ORE.get().defaultBlockState(), 12));
        context.register(SOUL_POWDER_KEY,
                new OreFeature(soulSandValleyReplaceables, ModBlocks.SOUL_POWDER.get().defaultBlockState(), 20));
        context.register(SOULSTONE_KEY,
                new OreFeature(soulSandValleyReplaceables, ModBlocks.SOULSTONE.get().defaultBlockState(), 20));


        context.register(PALE_OAK_SINGLE_KEY, new TreeFeature.Builder(
                BlockStateProvider.of(Blocks.PALE_OAK_LOG),
                new PaleOakTrunkPlacer(6, 2, 2),
                BlockStateProvider.of(Blocks.PALE_OAK_LEAVES),
                new SicklyFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0)),
                new ThreeLayersFeatureSize(1, 1, 0, 1, 2, OptionalInt.empty()),
                soilBeneathTree)
                .decorators(ImmutableList.of(new PaleMossDecorator(0.15F, 0.4F, 0.8F)))
                .ignoreVines().build());


        context.register(DARK_OAK_SINGLE_KEY,
                createStraightBlobTree(Blocks.DARK_OAK_LOG, Blocks.DARK_OAK_LEAVES, 7, 4, 4, 4, soilBeneathTree).build());

        context.register(MEGA_OAK_KEY, new TreeFeature.Builder(
                BlockStateProvider.of(Blocks.OAK_LOG),
                new GiantBranchingTrunkPlacer(16, 3, 3,
                        new TrunkShape(ConstantInt.of(1), 0.4F, 2, 0.6F, 0.65F, 4, UniformInt.of(2, 5), 0.25F),
                        new BranchShape(UniformInt.of(8, 11), UniformInt.of(6, 8), 0.35F, 0.35F, 0.7F, UniformInt.of(-1, 0))),
                BlockStateProvider.of(Blocks.OAK_LEAVES),
                new ClumpFoliagePlacer(ConstantInt.of(4), ConstantInt.of(0), 2),
                new TwoLayersFeatureSize(1, 1, 2),
                soilBeneathTree)
                .ignoreVines()
                .build());

        context.register(MEGA_SWAMP_OAK_KEY, new TreeFeature.Builder(
                BlockStateProvider.of(Blocks.OAK_LOG),
                new GiantBranchingTrunkPlacer(12, 2, 2,
                        new TrunkShape(ConstantInt.of(1), 0.4F, 2, 0.6F, 0.6F, 4, UniformInt.of(2, 3), 0),
                        new BranchShape(UniformInt.of(6, 8), UniformInt.of(5, 7), 0.3F, 0.45F, 0.6F, UniformInt.of(-1, 1))),
                BlockStateProvider.of(Blocks.OAK_LEAVES),
                new DroopingFoliagePlacer(ConstantInt.of(3), ConstantInt.of(0)),
                Optional.of(new StiltRootPlacer(ConstantInt.of(2), BlockStateProvider.holderOf(Blocks.OAK_WOOD),
                        Optional.empty(), UniformInt.of(5, 7), UniformInt.of(2, 4))),
                new TwoLayersFeatureSize(1, 1, 2),
                soilBeneathTree)
                .decorators(List.of(new LeaveVineDecorator(0.45F)))
                .build());

        context.register(MEGA_BIRCH_KEY, new TreeFeature.Builder(
                BlockStateProvider.of(Blocks.BIRCH_LOG),
                new GiantBranchingTrunkPlacer(24, 3, 3,
                        new TrunkShape(UniformInt.of(2, 3), 0.15F, 4, 0.7F, 0.15F, 2, UniformInt.of(1, 2), 0),
                        new BranchShape(UniformInt.of(4, 6), UniformInt.of(2, 4), 0.4F, 0.45F, 0.3F, UniformInt.of(-1, 0))),
                BlockStateProvider.of(Blocks.BIRCH_LEAVES),
                new ClumpFoliagePlacer(ConstantInt.of(3), ConstantInt.of(0), 2),
                new TwoLayersFeatureSize(1, 1, 2),
                soilBeneathTree)
                .ignoreVines()
                .build());

        context.register(MEGA_ACACIA_KEY, new TreeFeature.Builder(
                BlockStateProvider.of(Blocks.ACACIA_LOG),
                new GiantAcaciaTrunkPlacer(13, 2, 1),
                BlockStateProvider.of(Blocks.ACACIA_LEAVES),
                new UmbrellaFoliagePlacer(ConstantInt.of(4), ConstantInt.of(0)),
                new TwoLayersFeatureSize(1, 1, 2),
                soilBeneathTree)
                .ignoreVines()
                .build());

        WeightedList.Builder<BlockState> pinkPetals = WeightedList.builder();
        for (int amount = 1; amount <= 4; amount++) {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                pinkPetals.add(Blocks.PINK_PETALS.defaultBlockState().setValue(FlowerBedBlock.AMOUNT, amount).setValue(FlowerBedBlock.FACING, direction));
            }
        }
        context.register(MEGA_CHERRY_KEY, new TreeFeature.Builder(
                BlockStateProvider.of(Blocks.CHERRY_LOG),
                new GiantBranchingTrunkPlacer(13, 2, 2,
                        new TrunkShape(ConstantInt.of(1), 0.4F, 3, 1.6F, 0.6F, 3, UniformInt.of(1, 4), 0),
                        new BranchShape(UniformInt.of(7, 9), UniformInt.of(6, 8), 0.4F, 0.4F, 0.7F, UniformInt.of(-1, 0))),
                BlockStateProvider.of(Blocks.CHERRY_LEAVES),
                new CherryFoliagePlacer(ConstantInt.of(4), ConstantInt.of(0), ConstantInt.of(5), 0.25F, 0.5F, 0.4F, 0.6F),
                new TwoLayersFeatureSize(1, 1, 2),
                soilBeneathTree)
                .decorators(List.of(new PlaceOnGroundDecorator(200, 5, 2, Holder.direct(RuleBasedStateProvider.ifTrueThenProvide(
                        BlockPredicate.wouldSurvive(Blocks.PINK_PETALS), new WeightedStateProvider(pinkPetals))))))
                .ignoreVines()
                .build());

        context.register(MEGA_MANGROVE_KEY, new TreeFeature.Builder(
                BlockStateProvider.of(Blocks.MANGROVE_LOG),
                new GiantBranchingTrunkPlacer(12, 3, 3,
                        new TrunkShape(ConstantInt.of(1), 0.4F, 2, 0.8F, 0.55F, 0, ConstantInt.of(0), 0),
                        new BranchShape(UniformInt.of(7, 10), UniformInt.of(4, 7), 0.35F, 0.35F, 0.6F, UniformInt.of(-1, 1))),
                BlockStateProvider.of(Blocks.MANGROVE_LEAVES),
                new ClumpFoliagePlacer(ConstantInt.of(3), ConstantInt.of(0), 2),
                Optional.of(new StiltRootPlacer(UniformInt.of(5, 8), BlockStateProvider.holderOf(Blocks.MANGROVE_ROOTS),
                        Optional.of(new AboveRootPlacement(BlockStateProvider.holderOf(Blocks.MOSS_CARPET), 0.5F)),
                        UniformInt.of(6, 8), UniformInt.of(3, 5))),
                new TwoLayersFeatureSize(1, 1, 2),
                soilBeneathTree)
                .decorators(List.of(
                        new LeaveVineDecorator(0.125F),
                        new AttachedToLeavesDecorator(0.14F, 1, 0,
                                Holder.direct(new RandomizedIntStateProvider(
                                        BlockStateProvider.of(Blocks.MANGROVE_PROPAGULE.defaultBlockState().setValue(MangrovePropaguleBlock.HANGING, true)),
                                        MangrovePropaguleBlock.AGE, UniformInt.of(0, 4))),
                                2, List.of(Direction.DOWN))))
                .ignoreVines()
                .build());

        context.register(MEGA_AZALEA_KEY, new TreeFeature.Builder(
                BlockStateProvider.of(Blocks.OAK_LOG),
                new GiantBranchingTrunkPlacer(9, 2, 2,
                        new TrunkShape(ConstantInt.of(1), 0.25F, 4, 1.5F, 0.55F, 3, UniformInt.of(2, 4), 0),
                        new BranchShape(UniformInt.of(7, 9), UniformInt.of(4, 6), 0.3F, 0.4F, 0.6F, UniformInt.of(-1, 0))),
                new WeightedStateProvider(WeightedList.<BlockState>builder()
                        .add(Blocks.AZALEA_LEAVES.defaultBlockState(), 2)
                        .add(Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState(), 1)),
                new ClumpFoliagePlacer(ConstantInt.of(3), ConstantInt.of(0), 2),
                new TwoLayersFeatureSize(1, 1, 2),
                BlockStateProvider.holderOf(Blocks.ROOTED_DIRT))
                .decorators(List.of(new PlaceOnGroundDecorator(120, 4, 2, Holder.direct(RuleBasedStateProvider.ifTrueThenProvide(
                        BlockPredicate.wouldSurvive(Blocks.AZALEA),
                        new WeightedStateProvider(WeightedList.<BlockState>builder()
                                .add(Blocks.MOSS_CARPET.defaultBlockState(), 10)
                                .add(Blocks.AZALEA.defaultBlockState(), 1)
                                .add(Blocks.FLOWERING_AZALEA.defaultBlockState(), 1)))))))
                .ignoreVines()
                .build());

        context.register(ROOTED_MEGA_AZALEA_KEY, new RootSystemFeature(
                PlacementUtils.inlinePlaced(context.lookup(Registries.FEATURE).getOrThrow(MEGA_AZALEA_KEY)),
                3, 0, 0, 3, context.lookup(Registries.BLOCK).getOrThrow(BlockTags.AZALEA_ROOT_REPLACEABLE),
                BlockStateProvider.holderOf(Blocks.ROOTED_DIRT), 20, 100, 3, 2,
                BlockStateProvider.holderOf(Blocks.HANGING_ROOTS), 20, 2,
                BlockPredicate.allOf(
                        BlockPredicate.anyOf(BlockPredicate.ONLY_IN_AIR_PREDICATE, BlockPredicate.matchesTag(BlockTags.REPLACEABLE_BY_TREES)),
                        BlockPredicate.matchesTag(Direction.DOWN, BlockTags.AZALEA_GROWS_ON))));

        context.register(MEGA_RED_POPLAR_KEY, createMegaPoplar(Blocks.RED_POPLAR_LEAVES, soilBeneathTree));
        context.register(MEGA_ORANGE_POPLAR_KEY, createMegaPoplar(Blocks.ORANGE_POPLAR_LEAVES, soilBeneathTree));
        context.register(MEGA_YELLOW_POPLAR_KEY, createMegaPoplar(Blocks.YELLOW_POPLAR_LEAVES, soilBeneathTree));

        context.register(MEGA_CRIMSON_FUNGUS_KEY, new MegaFungusFeature(
                Blocks.CRIMSON_STEM.defaultBlockState(), Blocks.NETHER_WART_BLOCK.defaultBlockState(), Blocks.SHROOMLIGHT.defaultBlockState(),
                UniformInt.of(16, 24), 7, 5, 1, UniformInt.of(2, 3), true));

        context.register(MEGA_WARPED_FUNGUS_KEY, new MegaFungusFeature(
                Blocks.WARPED_STEM.defaultBlockState(), Blocks.WARPED_WART_BLOCK.defaultBlockState(), Blocks.SHROOMLIGHT.defaultBlockState(),
                UniformInt.of(18, 28), 6, 3, 3, UniformInt.of(1, 2), false));
    }

    private static TreeFeature createMegaPoplar(Block leaves, Holder<BlockStateProvider> soilBeneathTree) {
        return new TreeFeature.Builder(
                BlockStateProvider.of(Blocks.POPLAR_LOG),
                new GiantBranchingTrunkPlacer(12, 2, 2,
                        new TrunkShape(ConstantInt.of(1), 0.4F, 0, 0.4F, 0.7F, 3, UniformInt.of(1, 4), 0),
                        new BranchShape(UniformInt.of(12, 14), UniformInt.of(8, 9), 0.1F, 0.6F, 0.6F, UniformInt.of(-1, 0))),
                BlockStateProvider.of(leaves),
                new ClumpFoliagePlacer(ConstantInt.of(4), ConstantInt.of(0), 2),
                new TwoLayersFeatureSize(1, 1, 2),
                soilBeneathTree)
                .decorators(List.of(new ShelfMushroomDecorator(0.4F)))
                .ignoreVines()
                .build();
    }

    public static ResourceKey<Feature> registerKey(String name) {
        return ResourceKey.create(Registries.FEATURE, EssenceOfMinecraft.modIdentifier(name));
    }
}
