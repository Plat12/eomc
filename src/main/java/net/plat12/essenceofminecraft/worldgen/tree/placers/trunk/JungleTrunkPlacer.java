package net.plat12.essenceofminecraft.worldgen.tree.placers.trunk;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.feature.TreeFeature;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FoliagePlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.TrunkPlacerType;
import net.plat12.essenceofminecraft.worldgen.tree.placers.ModTreePlacers;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

public class JungleTrunkPlacer extends TrunkPlacer {
    public static final MapCodec<JungleTrunkPlacer> CODEC = RecordCodecBuilder.mapCodec(instance ->
            trunkPlacerParts(instance).apply(instance, JungleTrunkPlacer::new));

    public JungleTrunkPlacer(int baseHeight, int heightRandA, int heightRandB) {
        super(baseHeight, heightRandA, heightRandB);
    }

    @Override
    protected TrunkPlacerType<?> type() {
        return ModTreePlacers.JUNGLE_TRUNK_PLACER.get();
    }

    @Override
    public List<FoliagePlacer.FoliageAttachment> placeTrunk(WorldGenLevel level, BiConsumer<BlockPos, BlockState> trunkSetter,
                                                            RandomSource random, int treeHeight, BlockPos origin, TreeFeature config) {
        placeBelowTrunkBlock(level, trunkSetter, random, origin.below(), config);
        for (int y = 0; y < treeHeight; y++) {
            placeLog(level, trunkSetter, random, origin.above(y), config);
        }

        float shape = random.nextFloat();
        if (shape < 0.4F && treeHeight >= 7) {
            return List.of(new FoliagePlacer.FoliageAttachment(origin.above(treeHeight), 2, false));
        }

        List<FoliagePlacer.FoliageAttachment> crowns = new ArrayList<>();
        crowns.add(new FoliagePlacer.FoliageAttachment(origin.above(treeHeight), 0, false));
        if (shape > 0.6F && treeHeight >= 8) {
            Direction side = Direction.Plane.HORIZONTAL.getRandomDirection(random);
            BlockPos branchPos = origin.above(treeHeight - 4);
            for (int i = 1; i <= 2; i++) {
                placeLog(level, trunkSetter, random, branchPos.relative(side, i), config,
                        state -> state.trySetValue(BlockStateProperties.AXIS, side.getAxis()));
            }
            crowns.add(new FoliagePlacer.FoliageAttachment(branchPos.relative(side, 2).above(), 0, false));
        }
        return crowns;
    }
}
