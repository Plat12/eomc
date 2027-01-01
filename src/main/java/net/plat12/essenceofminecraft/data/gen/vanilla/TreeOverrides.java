package net.plat12.essenceofminecraft.data.gen.vanilla;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.Registry;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FancyFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.MegaPineFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.plat12.essenceofminecraft.worldgen.tree.placers.foliage.CanopyFoliagePlacer;
import net.plat12.essenceofminecraft.worldgen.tree.placers.foliage.DroopingFoliagePlacer;
import net.plat12.essenceofminecraft.worldgen.tree.placers.trunk.*;
import net.plat12.essenceofminecraft.worldgen.tree.placers.trunk.GiantBranchingTrunkPlacer.BranchShape;
import net.plat12.essenceofminecraft.worldgen.tree.placers.trunk.GiantBranchingTrunkPlacer.TrunkShape;

import java.util.stream.Stream;

public class TreeOverrides {
    public static void bootstrap(BootstrapContext<Feature> context) {
        TreeFeatures.bootstrap(new BootstrapContext<>() {
            @Override
            public Holder.Reference<Feature> register(ResourceKey<Feature> key, Feature feature) {
                if (!(feature instanceof TreeFeature tree)) return null;
                TreeFeature reshapedTree = reshape(key, tree);
                return reshapedTree == null ? null : context.register(key, reshapedTree);
            }

            @Override
            public <S> HolderGetter<S> lookup(ResourceKey<? extends Registry<? extends S>> key) {
                return context.lookup(key);
            }

            @Override
            public <S> Stream<Holder.Reference<S>> listContextElements(ResourceKey<? extends Registry<? extends S>> key) {
                return context.listContextElements(key);
            }
        });
    }

    private static TreeFeature reshape(ResourceKey<Feature> key, TreeFeature tree) {
        String name = key.identifier().getPath();
        if (name.startsWith("super_birch")) {
            return withShape(tree, new BareBranchTrunkPlacer(10, 2, 2), new FancyFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 4));
        } else if (name.startsWith("birch")) {
            return withShape(tree, new BareBranchTrunkPlacer(7, 4, 3), new FancyFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 4));
        } else if (key == TreeFeatures.SWAMP_OAK) {
            return withShape(tree, new SwampOakTrunkPlacer(5, 3, 0), new DroopingFoliagePlacer(ConstantInt.of(3), ConstantInt.of(0)));
        } else if (key == TreeFeatures.JUNGLE_TREE || key == TreeFeatures.JUNGLE_TREE_NO_VINE) {
            return withShape(tree, new JungleTrunkPlacer(4, 8, 0), new CanopyFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 3));
        } else if (key == TreeFeatures.DARK_OAK || key == TreeFeatures.DARK_OAK_LEAF_LITTER) {
            return withShape(tree, new BroadTrunkPlacer(8, 2, 2, 0), tree.foliagePlacer());
        } else if (name.startsWith("pale_oak")) {
            return withShape(tree, new BroadTrunkPlacer(9, 2, 2, 2), tree.foliagePlacer());
        } else if (key == TreeFeatures.MEGA_JUNGLE_TREE) {
            return withShape(tree, new GiantBranchingTrunkPlacer(18, 4, 12,
                    new TrunkShape(ConstantInt.of(1), 0.5F, 2, 0, 1, 5, UniformInt.of(2, 5), 0),
                    new BranchShape(UniformInt.of(4, 7), UniformInt.of(5, 7), 0.4F, 0.5F, 0.4F, UniformInt.of(-2, -1))), tree.foliagePlacer());
        } else if (key == TreeFeatures.MEGA_SPRUCE || key == TreeFeatures.MEGA_PINE) {
            return withShape(tree, new GiantBranchingTrunkPlacer(18, 3, 12,
                    new TrunkShape(ConstantInt.of(1), 1, 0, 0, 1, 3, UniformInt.of(1, 3), 0),
                    new BranchShape(ConstantInt.of(0), ConstantInt.of(1), 0, 0, 0, ConstantInt.of(0))),
                    key == TreeFeatures.MEGA_PINE
                            ? new MegaPineFoliagePlacer(ConstantInt.of(0), ConstantInt.of(0), UniformInt.of(8, 12)) : tree.foliagePlacer());
        }
        return null;
    }

    private static TreeFeature withShape(TreeFeature tree, TrunkPlacer trunkPlacer, FoliagePlacer foliagePlacer) {
        TreeFeature.Builder builder = new TreeFeature.Builder(
                tree.trunkProvider(), trunkPlacer, tree.foliageProvider(), foliagePlacer, tree.rootPlacer(), tree.minimumSize(), tree.belowTrunkProvider())
                .decorators(tree.decorators());
        return tree.ignoreVines() ? builder.ignoreVines().build() : builder.build();
    }
}
