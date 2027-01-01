package net.plat12.essenceofminecraft.worldgen.tree.placers;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FancyFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacerType;
import net.minecraft.world.level.levelgen.feature.rootplacers.RootPlacerType;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.trunkplacers.FancyTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.plat12.essenceofminecraft.EssenceOfMinecraft;
import net.plat12.essenceofminecraft.worldgen.tree.placers.foliage.*;
import net.plat12.essenceofminecraft.worldgen.tree.placers.root.StiltRootPlacer;
import net.plat12.essenceofminecraft.worldgen.tree.placers.trunk.*;

import java.util.OptionalInt;

public class ModTreePlacers {
    public static final DeferredRegister<TrunkPlacerType<?>> TRUNK_PLACERS =
            DeferredRegister.create(Registries.TRUNK_PLACER_TYPE, EssenceOfMinecraft.MOD_ID);

    public static final DeferredRegister<FoliagePlacerType<?>> FOLIAGE_PLACERS =
            DeferredRegister.create(Registries.FOLIAGE_PLACER_TYPE, EssenceOfMinecraft.MOD_ID);

    public static final DeferredRegister<RootPlacerType<?>> ROOT_PLACERS =
            DeferredRegister.create(Registries.ROOT_PLACER_TYPE, EssenceOfMinecraft.MOD_ID);

    public static final DeferredHolder<TrunkPlacerType<?>, TrunkPlacerType<BareBranchTrunkPlacer>> BARE_BRANCH_TRUNK_PLACER = TRUNK_PLACERS.register("bare_branch_trunk_placer", () -> new TrunkPlacerType<>(BareBranchTrunkPlacer.CODEC));
    public static final DeferredHolder<TrunkPlacerType<?>, TrunkPlacerType<BroadTrunkPlacer>> BROAD_TRUNK_PLACER = TRUNK_PLACERS.register("broad_trunk_placer", () -> new TrunkPlacerType<>(BroadTrunkPlacer.CODEC));
    public static final DeferredHolder<TrunkPlacerType<?>, TrunkPlacerType<GiantAcaciaTrunkPlacer>> GIANT_ACACIA_TRUNK_PLACER = TRUNK_PLACERS.register("giant_acacia_trunk_placer", () -> new TrunkPlacerType<>(GiantAcaciaTrunkPlacer.CODEC));
    public static final DeferredHolder<TrunkPlacerType<?>, TrunkPlacerType<GiantBranchingTrunkPlacer>> GIANT_BRANCHING_TRUNK_PLACER = TRUNK_PLACERS.register("giant_branching_trunk_placer", () -> new TrunkPlacerType<>(GiantBranchingTrunkPlacer.CODEC));
    public static final DeferredHolder<TrunkPlacerType<?>, TrunkPlacerType<JungleTrunkPlacer>> JUNGLE_TRUNK_PLACER = TRUNK_PLACERS.register("jungle_trunk_placer", () -> new TrunkPlacerType<>(JungleTrunkPlacer.CODEC));
    public static final DeferredHolder<TrunkPlacerType<?>, TrunkPlacerType<PaleOakTrunkPlacer>> PALE_OAK_TRUNK_PLACER = TRUNK_PLACERS.register("pale_oak_trunk_placer", () -> new TrunkPlacerType<>(PaleOakTrunkPlacer.CODEC));
    public static final DeferredHolder<TrunkPlacerType<?>, TrunkPlacerType<SwampOakTrunkPlacer>> SWAMP_OAK_TRUNK_PLACER = TRUNK_PLACERS.register("swamp_oak_trunk_placer", () -> new TrunkPlacerType<>(SwampOakTrunkPlacer.CODEC));

    public static final DeferredHolder<FoliagePlacerType<?>, FoliagePlacerType<CanopyFoliagePlacer>> CANOPY_FOLIAGE_PLACER = FOLIAGE_PLACERS.register("canopy_foliage_placer", () -> new FoliagePlacerType<>(CanopyFoliagePlacer.CODEC));
    public static final DeferredHolder<FoliagePlacerType<?>, FoliagePlacerType<ClumpFoliagePlacer>> CLUMP_FOLIAGE_PLACER = FOLIAGE_PLACERS.register("clump_foliage_placer", () -> new FoliagePlacerType<>(ClumpFoliagePlacer.CODEC));
    public static final DeferredHolder<FoliagePlacerType<?>, FoliagePlacerType<DroopingFoliagePlacer>> DROOPING_FOLIAGE_PLACER = FOLIAGE_PLACERS.register("drooping_foliage_placer", () -> new FoliagePlacerType<>(DroopingFoliagePlacer.CODEC));
    public static final DeferredHolder<FoliagePlacerType<?>, FoliagePlacerType<SicklyFoliagePlacer>> SICKLY_FOLIAGE_PLACER = FOLIAGE_PLACERS.register("sickly_foliage_placer", () -> new FoliagePlacerType<>(SicklyFoliagePlacer.CODEC));
    public static final DeferredHolder<FoliagePlacerType<?>, FoliagePlacerType<UmbrellaFoliagePlacer>> UMBRELLA_FOLIAGE_PLACER = FOLIAGE_PLACERS.register("umbrella_foliage_placer", () -> new FoliagePlacerType<>(UmbrellaFoliagePlacer.CODEC));

    public static final DeferredHolder<RootPlacerType<?>, RootPlacerType<StiltRootPlacer>> STILT_ROOT_PLACER = ROOT_PLACERS.register("stilt_root_placer", () -> new RootPlacerType<>(StiltRootPlacer.CODEC));

    public static void register(IEventBus eventBus) {
        TRUNK_PLACERS.register(eventBus);
        FOLIAGE_PLACERS.register(eventBus);
        ROOT_PLACERS.register(eventBus);
    }

    public static TreeFeature.Builder createStraightBlobTree(
            Block logBlock, Block leavesBlock, int baseHeight, int heightRandA, int heightRandB, int radius,
            Holder<BlockStateProvider> belowTrunkProvider
    ) {
        return new TreeFeature.Builder(
                BlockStateProvider.of(logBlock),
                new StraightTrunkPlacer(baseHeight, heightRandA, heightRandB),
                BlockStateProvider.of(leavesBlock),
                new BlobFoliagePlacer(ConstantInt.of(radius), ConstantInt.of(0), 3),
                new TwoLayersFeatureSize(1, 0, 1),
                belowTrunkProvider
        );
    }

    public static TreeFeature.Builder createFancyTree(Block log, Block leaves, int baseHeight,
                                                                             int randomHeight1, int randomHeight2, int foliageRadius,
                                                      int foliageOffset, int foliageHeight,
                                                      Holder<BlockStateProvider> belowTrunkProvider) {
        return new TreeFeature.Builder(
                BlockStateProvider.of(log),
                new FancyTrunkPlacer(baseHeight, randomHeight1, randomHeight2),
                BlockStateProvider.of(leaves),
                new FancyFoliagePlacer(ConstantInt.of(foliageRadius), ConstantInt.of(foliageOffset), foliageHeight),
                new TwoLayersFeatureSize(0, 0, 0, OptionalInt.of(baseHeight + 1)),
                belowTrunkProvider
        )
                .ignoreVines();
    }
}
